// run_schema.mjs
// Executes schema.sql against the Neon PostgreSQL database.
// Usage: node run_schema.mjs
//
// Requires the 'pg' package:
//   npm install pg   (run once inside backend/src/main/resources/ or project root)

import { readFileSync } from "fs";
import { createRequire } from "module";
import { fileURLToPath } from "url";
import path from "path";

// ── resolve __dirname in ESM ───────────────────────────────────────────────
const __filename = fileURLToPath(import.meta.url);
const __dirname  = path.dirname(__filename);

// ── dynamically require 'pg' (CommonJS module) from ESM ───────────────────
const require = createRequire(import.meta.url);
let pg;
try {
  pg = require("pg");
} catch {
  console.error(
    "\n❌  'pg' package not found.\n" +
    "   Run:  npm install pg\n" +
    "   then re-run this script.\n"
  );
  process.exit(1);
}
const { Client } = pg;

// ── connection config ──────────────────────────────────────────────────────
const CONNECTION_STRING =
  "postgresql://neondb_owner:npg_3uQ0LESHqlVO@ep-orange-forest-a1qmoduz-pooler.ap-southeast-1.aws.neon.tech/neondb?sslmode=require";

// ── helpers ────────────────────────────────────────────────────────────────
const RESET  = "\x1b[0m";
const GREEN  = "\x1b[32m";
const YELLOW = "\x1b[33m";
const RED    = "\x1b[31m";
const CYAN   = "\x1b[36m";
const BOLD   = "\x1b[1m";

const log = {
  info  : (msg) => console.log(`${CYAN}ℹ  ${RESET}${msg}`),
  ok    : (msg) => console.log(`${GREEN}✔  ${RESET}${msg}`),
  warn  : (msg) => console.log(`${YELLOW}⚠  ${RESET}${msg}`),
  error : (msg) => console.error(`${RED}✖  ${RESET}${msg}`),
  title : (msg) => console.log(`\n${BOLD}${CYAN}${msg}${RESET}\n`),
  divider: ()  => console.log("─".repeat(60)),
};

// ── main ───────────────────────────────────────────────────────────────────
async function main() {
  log.title("🏥  Hospital Management System — Schema Installer");
  log.divider();

  // 1. Read schema.sql -------------------------------------------------------
  const schemaPath = path.join(__dirname, "schema.sql");
  let sql;
  try {
    sql = readFileSync(schemaPath, "utf8");
    log.ok(`Schema file loaded: ${schemaPath}`);
    log.info(`File size: ${(sql.length / 1024).toFixed(1)} KB  |  Lines: ${sql.split("\n").length}`);
  } catch (err) {
    log.error(`Cannot read schema.sql: ${err.message}`);
    process.exit(1);
  }

  // 2. Connect to Neon -------------------------------------------------------
  const client = new Client({
    connectionString: CONNECTION_STRING,
    ssl: { rejectUnauthorized: false },
    connectionTimeoutMillis: 15_000,
    statement_timeout      : 60_000,
  });

  log.divider();
  log.info("Connecting to Neon PostgreSQL …");
  try {
    await client.connect();
    log.ok("Connected successfully.");
  } catch (err) {
    log.error(`Connection failed: ${err.message}`);
    process.exit(1);
  }

  // 3. Check server version --------------------------------------------------
  try {
    const { rows } = await client.query("SELECT version()");
    log.info(`Server: ${rows[0].version.split(",")[0]}`);
  } catch {
    // non-fatal
  }

  // 4. Execute schema --------------------------------------------------------
  log.divider();
  log.info("Executing schema …");

  const startTime = Date.now();
  try {
    await client.query(sql);
    const elapsed = ((Date.now() - startTime) / 1000).toFixed(2);
    log.ok(`Schema executed successfully in ${elapsed}s.`);
  } catch (err) {
    log.error(`Schema execution failed:\n   ${err.message}`);
    if (err.position) {
      const lines  = sql.substring(0, parseInt(err.position, 10)).split("\n");
      const lineNo = lines.length;
      const col    = lines[lines.length - 1].length + 1;
      log.error(`Roughly at line ${lineNo}, column ${col}`);
    }
    await client.end();
    process.exit(1);
  }

  // 5. Verify created objects ------------------------------------------------
  log.divider();
  log.info("Verifying created objects …\n");

  const tableQuery = `
    SELECT tablename
    FROM   pg_tables
    WHERE  schemaname = 'public'
    ORDER  BY tablename;
  `;

  const viewQuery = `
    SELECT viewname
    FROM   pg_views
    WHERE  schemaname = 'public'
    ORDER  BY viewname;
  `;

  const indexQuery = `
    SELECT indexname, tablename
    FROM   pg_indexes
    WHERE  schemaname = 'public'
      AND  indexname  NOT LIKE '%_pkey'
    ORDER  BY tablename, indexname;
  `;

  const enumQuery = `
    SELECT t.typname  AS enum_name,
           string_agg(e.enumlabel, ', ' ORDER BY e.enumsortorder) AS values
    FROM   pg_type       t
    JOIN   pg_enum       e ON e.enumtypid = t.oid
    JOIN   pg_catalog.pg_namespace n ON n.oid = t.typnamespace
    WHERE  n.nspname = 'public'
    GROUP  BY t.typname
    ORDER  BY t.typname;
  `;

  try {
    const [tables, views, indexes, enums] = await Promise.all([
      client.query(tableQuery),
      client.query(viewQuery),
      client.query(indexQuery),
      client.query(enumQuery),
    ]);

    console.log(`${BOLD}Tables (${tables.rowCount}):${RESET}`);
    tables.rows.forEach((r) => console.log(`   ${GREEN}▸${RESET} ${r.tablename}`));

    console.log(`\n${BOLD}Views (${views.rowCount}):${RESET}`);
    views.rows.forEach((r) => console.log(`   ${CYAN}▸${RESET} ${r.viewname}`));

    console.log(`\n${BOLD}Custom Indexes (${indexes.rowCount}):${RESET}`);
    indexes.rows.forEach((r) =>
      console.log(`   ${YELLOW}▸${RESET} ${r.indexname}  ${RESET}→ ${r.tablename}`)
    );

    console.log(`\n${BOLD}ENUM Types (${enums.rowCount}):${RESET}`);
    enums.rows.forEach((r) =>
      console.log(`   ${CYAN}▸${RESET} ${r.enum_name}: ${YELLOW}${r.values}${RESET}`)
    );
  } catch (err) {
    log.warn(`Could not verify objects: ${err.message}`);
  }

  // 6. Seed data confirmation ------------------------------------------------
  log.divider();
  try {
    const { rows: staffRows } = await client.query(
      "SELECT name, email, role FROM staff LIMIT 5"
    );
    if (staffRows.length > 0) {
      console.log(`\n${BOLD}Seed — Staff:${RESET}`);
      staffRows.forEach((r) =>
        console.log(`   ${GREEN}▸${RESET} [${r.role}] ${r.name} <${r.email}>`)
      );
    }

    const { rows: roomRows } = await client.query(
      "SELECT room_number, type, status FROM rooms ORDER BY room_number"
    );
    if (roomRows.length > 0) {
      console.log(`\n${BOLD}Seed — Rooms:${RESET}`);
      roomRows.forEach((r) =>
        console.log(`   ${GREEN}▸${RESET} ${r.room_number}  [${r.type}]  ${r.status}`)
      );
    }

    const { rows: pharmRows } = await client.query(
      "SELECT name, location, available FROM pharmacies LIMIT 5"
    );
    if (pharmRows.length > 0) {
      console.log(`\n${BOLD}Seed — Pharmacies:${RESET}`);
      pharmRows.forEach((r) =>
        console.log(`   ${GREEN}▸${RESET} ${r.name}  @  ${r.location}  (available: ${r.available})`)
      );
    }
  } catch (err) {
    log.warn(`Seed data check failed: ${err.message}`);
  }

  // 7. Done ------------------------------------------------------------------
  await client.end();
  log.divider();
  log.ok("All done. Database is ready. 🎉");
  console.log(
    `\n${BOLD}Next steps:${RESET}\n` +
    `  1. Update the admin password hash in the ${CYAN}staff${RESET} table.\n` +
    `  2. Configure ${CYAN}application.properties${RESET} with your datasource URL.\n` +
    `  3. Start the Spring Boot backend.\n`
  );
}

main().catch((err) => {
  log.error(`Unexpected error: ${err.message}`);
  console.error(err);
  process.exit(1);
});
