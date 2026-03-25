import React, { useState } from 'react';
import {
    Search, Bell, FileText, Download, Pill, Calendar, Clock,
    User, ChevronDown, ChevronUp, MessageSquareText, X, Send, CheckCircle
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import PatientSidebar from '../../components/patient/PatientSidebar';

const prescriptions = [
    {
        id: 'RX-2026-001',
        doctor: 'Dr. Sarah Jenkins',
        specialization: 'Senior Cardiologist',
        date: 'Sep 15, 2026',
        diagnosis: 'Hypertension & mild arrhythmia',
        notes: 'Avoid strenuous exercise. Monitor BP daily.',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Sarah&backgroundColor=e0f2fe',
        medicines: [
            { name: 'Amlodipine', dosage: '5mg', frequency: 'Once daily (morning)', duration: '30 days' },
            { name: 'Atorvastatin', dosage: '20mg', frequency: 'Once daily (night)', duration: '30 days' },
            { name: 'Aspirin', dosage: '75mg', frequency: 'Once daily (morning)', duration: '30 days' },
        ],
    },
    {
        id: 'RX-2026-002',
        doctor: 'Dr. Nina Silva',
        specialization: 'Dermatologist',
        date: 'Aug 02, 2026',
        diagnosis: 'Contact dermatitis',
        notes: 'Keep affected area clean and dry. Avoid scratching.',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Nina&backgroundColor=fce7f3',
        medicines: [
            { name: 'Betamethasone Cream', dosage: '0.1%', frequency: 'Apply twice daily', duration: '14 days' },
            { name: 'Cetirizine', dosage: '10mg', frequency: 'Once daily (night)', duration: '14 days' },
        ],
    },
];

const downloadPrescriptionPDF = async (prescription) => {
    // Generate a printable HTML page and trigger download using browser print API
    const medicineRows = prescription.medicines.map(m => `
        <tr>
            <td style="padding:10px 14px;font-weight:600;color:#0f172a;">${m.name}</td>
            <td style="padding:10px 14px;color:#475569;">${m.dosage}</td>
            <td style="padding:10px 14px;color:#475569;">${m.frequency}</td>
            <td style="padding:10px 14px;color:#475569;">${m.duration}</td>
        </tr>
    `).join('');

    const htmlContent = `
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Prescription ${prescription.id}</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Arial, sans-serif; color: #0f172a; background: #fff; padding: 40px; }
        .header { display: flex; justify-content: space-between; align-items: flex-start; border-bottom: 3px solid #2563eb; padding-bottom: 20px; margin-bottom: 28px; }
        .clinic-name { font-size: 24px; font-weight: 900; color: #1e40af; letter-spacing: -0.5px; }
        .clinic-sub { font-size: 12px; color: #64748b; font-weight: 600; margin-top: 2px; }
        .rx-id { font-size: 13px; color: #64748b; text-align: right; }
        .rx-badge { font-size: 22px; font-weight: 900; color: #2563eb; }
        .meta-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; background: #f8faff; border: 1px solid #e2e8f0; border-radius: 12px; padding: 20px; margin-bottom: 24px; }
        .meta-item label { font-size: 11px; font-weight: 700; color: #94a3b8; text-transform: uppercase; letter-spacing: 0.08em; display: block; margin-bottom: 5px; }
        .meta-item span { font-size: 14px; font-weight: 600; color: #0f172a; }
        .section-title { font-size: 12px; font-weight: 800; text-transform: uppercase; letter-spacing: 0.1em; color: #2563eb; margin-bottom: 12px; }
        table { width: 100%; border-collapse: collapse; margin-bottom: 24px; }
        thead { background: #1e40af; color: white; }
        thead th { padding: 10px 14px; text-align: left; font-size: 12px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.05em; }
        tbody tr:nth-child(even) { background: #f8faff; }
        tbody tr { border-bottom: 1px solid #e2e8f0; }
        .notes-box { background: #fffbeb; border: 1px solid #fde68a; border-radius: 10px; padding: 16px; margin-bottom: 30px; }
        .notes-box label { font-size: 11px; font-weight: 700; color: #92400e; text-transform: uppercase; letter-spacing: 0.08em; display: block; margin-bottom: 6px; }
        .notes-box p { font-size: 14px; color: #78350f; }
        .footer { display: flex; justify-content: space-between; align-items: flex-end; border-top: 1px solid #e2e8f0; padding-top: 20px; }
        .sig-line { width: 180px; border-top: 2px solid #0f172a; margin-bottom: 6px; margin-top: 40px; }
        .sig-label { font-size: 11px; color: #64748b; font-weight: 600; }
        .disclaimer { font-size: 10px; color: #94a3b8; max-width: 300px; line-height: 1.5; }
        @media print { body { padding: 20px; } }
    </style>
</head>
<body>
    <div class="header">
        <div>
            <div class="clinic-name">🏥 Behealthy Clinic</div>
            <div class="clinic-sub">City General Hospital · +94 11 029 4203</div>
        </div>
        <div class="rx-id">
            <div class="rx-badge">℞</div>
            <div>${prescription.id}</div>
            <div style="color:#94a3b8;font-size:12px;">Issued: ${prescription.date}</div>
        </div>
    </div>

    <div class="meta-grid">
        <div class="meta-item"><label>Patient</label><span>Alex Johnson · #PT-8821</span></div>
        <div class="meta-item"><label>Date</label><span>${prescription.date}</span></div>
        <div class="meta-item"><label>Consulting Physician</label><span>${prescription.doctor}</span></div>
        <div class="meta-item"><label>Specialization</label><span>${prescription.specialization}</span></div>
        <div class="meta-item" style="grid-column:1/-1"><label>Diagnosis</label><span>${prescription.diagnosis}</span></div>
    </div>

    <div class="section-title">Prescribed Medicines</div>
    <table>
        <thead>
            <tr>
                <th>Medicine</th><th>Dosage</th><th>Frequency</th><th>Duration</th>
            </tr>
        </thead>
        <tbody>${medicineRows}</tbody>
    </table>

    <div class="notes-box">
        <label>⚠ Doctor's Notes</label>
        <p>${prescription.notes}</p>
    </div>

    <div class="footer">
        <div>
            <div class="sig-line"></div>
            <div class="sig-label">${prescription.doctor}</div>
            <div class="sig-label" style="color:#2563eb;">${prescription.specialization}</div>
        </div>
        <div class="disclaimer">This prescription is valid for 30 days from the date of issue. Please carry this document when collecting medicines from the pharmacy.</div>
    </div>
</body>
</html>`;

    const blob = new Blob([htmlContent], { type: 'text/html' });
    const url = URL.createObjectURL(blob);
    const printWindow = window.open(url, '_blank');
    if (printWindow) {
        printWindow.onload = () => {
            printWindow.print();
        };
    }
    setTimeout(() => URL.revokeObjectURL(url), 5000);
};

const PrescriptionCard = ({ prescription }) => {
    const [expanded, setExpanded] = useState(false);

    return (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden hover:shadow-md transition-shadow">
            {/* Card Header */}
            <div className="p-6">
                <div className="flex items-start justify-between">
                    <div className="flex items-center gap-4">
                        <div className="w-14 h-14 bg-blue-50 rounded-xl overflow-hidden shrink-0">
                            <img src={prescription.avatar} alt={prescription.doctor} className="w-full h-full object-cover" />
                        </div>
                        <div>
                            <div className="flex items-center gap-2 mb-0.5">
                                <h3 className="font-bold text-[#0f172a] text-base">{prescription.doctor}</h3>
                                <span className="bg-green-50 text-green-700 border border-green-100 text-[11px] font-bold px-2.5 py-0.5 rounded-full flex items-center gap-1">
                                    <CheckCircle size={11} /> Available
                                </span>
                            </div>
                            <p className="text-blue-600 text-sm font-medium">{prescription.specialization}</p>
                            <div className="flex items-center gap-4 text-xs font-semibold text-gray-400 mt-1.5">
                                <span className="flex items-center gap-1.5"><Calendar size={12} /> {prescription.date}</span>
                                <span className="flex items-center gap-1.5"><FileText size={12} /> {prescription.id}</span>
                                <span className="flex items-center gap-1.5"><Pill size={12} /> {prescription.medicines.length} medicines</span>
                            </div>
                        </div>
                    </div>

                    <div className="flex items-center gap-2">
                        <button
                            onClick={() => downloadPrescriptionPDF(prescription)}
                            className="flex items-center gap-2 bg-[#0f172a] hover:bg-slate-800 text-white px-4 py-2.5 rounded-xl text-sm font-semibold transition-colors shadow-sm"
                        >
                            <Download size={15} /> Download PDF
                        </button>
                        <button
                            onClick={() => setExpanded(!expanded)}
                            className="p-2.5 border border-gray-200 rounded-xl text-gray-500 hover:bg-gray-50 transition-colors"
                        >
                            {expanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
                        </button>
                    </div>
                </div>

                {/* Diagnosis */}
                <div className="mt-4 bg-[#f8f9fa] rounded-xl px-4 py-3">
                    <p className="text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Diagnosis</p>
                    <p className="text-[#0f172a] font-semibold text-sm">{prescription.diagnosis}</p>
                </div>
            </div>

            {/* Expanded medicines table */}
            {expanded && (
                <div className="border-t border-gray-100">
                    <div className="overflow-x-auto">
                        <table className="w-full text-left">
                            <thead>
                                <tr className="bg-[#f8faff]">
                                    <th className="py-3 px-6 text-[11px] font-bold text-blue-700 uppercase tracking-wider">Medicine</th>
                                    <th className="py-3 px-6 text-[11px] font-bold text-blue-700 uppercase tracking-wider">Dosage</th>
                                    <th className="py-3 px-6 text-[11px] font-bold text-blue-700 uppercase tracking-wider">Frequency</th>
                                    <th className="py-3 px-6 text-[11px] font-bold text-blue-700 uppercase tracking-wider">Duration</th>
                                </tr>
                            </thead>
                            <tbody>
                                {prescription.medicines.map((med, idx) => (
                                    <tr key={idx} className="border-t border-gray-50 hover:bg-gray-50/50 transition-colors">
                                        <td className="py-3.5 px-6">
                                            <div className="flex items-center gap-2">
                                                <div className="w-7 h-7 bg-blue-50 rounded-lg flex items-center justify-center shrink-0">
                                                    <Pill size={14} className="text-blue-600" />
                                                </div>
                                                <span className="font-bold text-[#0f172a] text-sm">{med.name}</span>
                                            </div>
                                        </td>
                                        <td className="py-3.5 px-6 text-gray-600 font-semibold text-sm">{med.dosage}</td>
                                        <td className="py-3.5 px-6 text-gray-600 font-medium text-sm">{med.frequency}</td>
                                        <td className="py-3.5 px-6 text-gray-600 font-medium text-sm">{med.duration}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    {/* Notes */}
                    <div className="px-6 py-4 bg-amber-50 border-t border-amber-100 flex items-start gap-3">
                        <div className="bg-amber-100 text-amber-700 p-1.5 rounded-lg shrink-0 mt-0.5">
                            <FileText size={14} />
                        </div>
                        <div>
                            <p className="text-[11px] font-bold text-amber-700 uppercase tracking-wider mb-1">Doctor's Notes</p>
                            <p className="text-sm text-amber-900 font-medium">{prescription.notes}</p>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

const Prescriptions = () => {
    const [search, setSearch] = useState('');
    const [isChatOpen, setIsChatOpen] = useState(false);

    const filtered = prescriptions.filter(p =>
        !search ||
        p.doctor.toLowerCase().includes(search.toLowerCase()) ||
        p.id.toLowerCase().includes(search.toLowerCase()) ||
        p.diagnosis.toLowerCase().includes(search.toLowerCase())
    );

    return (
        <div className="min-h-screen bg-[#f8f9fa] flex font-sans">
            <PatientSidebar />

            <div className="flex-1 ml-64">
                {/* Header */}
                <header className="bg-white px-8 py-5 border-b border-gray-100 flex items-center justify-between sticky top-0 z-10 shadow-sm">
                    <div className="w-[380px] relative">
                        <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400" size={17} />
                        <input
                            type="text"
                            placeholder="Search prescriptions, doctors, diagnosis..."
                            value={search}
                            onChange={e => setSearch(e.target.value)}
                            className="w-full bg-[#f8f9fa] border border-transparent rounded-xl pl-11 pr-4 py-2.5 focus:outline-none focus:bg-white focus:border-blue-500 focus:ring-2 focus:ring-blue-100 transition-all text-sm"
                        />
                    </div>
                    <div className="flex items-center gap-6">
                        <button className="p-2 text-gray-400 hover:bg-gray-100 rounded-full transition-colors relative">
                            <Bell size={20} />
                            <span className="absolute top-1.5 right-2 w-2 h-2 bg-red-500 rounded-full border border-white" />
                        </button>
                        <div className="flex items-center gap-3 pl-6 border-l border-gray-100 cursor-pointer">
                            <div className="text-right">
                                <p className="font-bold text-gray-900 text-sm">Alex Johnson</p>
                                <p className="text-xs text-gray-500 font-medium">Patient ID: #PT-8821</p>
                            </div>
                            <div className="w-10 h-10 bg-amber-100 rounded-full overflow-hidden border border-amber-200">
                                <img src={`https://api.dicebear.com/7.x/notionists/svg?seed=Alex&backgroundColor=fef3c7`} alt="Alex" className="w-full h-full object-cover" />
                            </div>
                        </div>
                    </div>
                </header>

                <main className="p-8 max-w-[1100px] mx-auto">
                    {/* Page Title */}
                    <div className="mb-8">
                        <h1 className="text-3xl font-extrabold text-[#0f172a] tracking-tight mb-1">My Prescriptions</h1>
                        <p className="text-gray-500 font-medium text-[15px]">View and download your prescriptions issued by your doctors.</p>
                    </div>

                    {/* Stats bar */}
                    <div className="grid grid-cols-3 gap-4 mb-8">
                        <div className="bg-white rounded-2xl p-5 border border-gray-100 shadow-sm flex items-center gap-4">
                            <div className="bg-blue-50 text-blue-600 p-3 rounded-xl"><FileText size={20} /></div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-wider">Total</p>
                                <p className="text-2xl font-black text-[#0f172a]">{prescriptions.length}</p>
                            </div>
                        </div>
                        <div className="bg-white rounded-2xl p-5 border border-gray-100 shadow-sm flex items-center gap-4">
                            <div className="bg-green-50 text-green-600 p-3 rounded-xl"><Pill size={20} /></div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-wider">Medicines</p>
                                <p className="text-2xl font-black text-[#0f172a]">{prescriptions.reduce((s, p) => s + p.medicines.length, 0)}</p>
                            </div>
                        </div>
                        <div className="bg-white rounded-2xl p-5 border border-gray-100 shadow-sm flex items-center gap-4">
                            <div className="bg-purple-50 text-purple-600 p-3 rounded-xl"><User size={20} /></div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-wider">Doctors</p>
                                <p className="text-2xl font-black text-[#0f172a]">{[...new Set(prescriptions.map(p => p.doctor))].length}</p>
                            </div>
                        </div>
                    </div>

                    {/* Prescription Cards */}
                    <div className="space-y-4">
                        {filtered.length === 0 ? (
                            <div className="bg-white rounded-2xl p-12 text-center border border-gray-100">
                                <FileText size={40} className="text-gray-200 mx-auto mb-3" />
                                <p className="font-bold text-gray-400">No prescriptions found</p>
                            </div>
                        ) : filtered.map(p => <PrescriptionCard key={p.id} prescription={p} />)}
                    </div>
                </main>
            </div>

            {/* Chatbot FAB */}
            <div className="fixed bottom-8 right-8 z-50 flex flex-col items-end">
                {isChatOpen && (
                    <div className="bg-white w-[360px] h-[480px] rounded-2xl shadow-2xl border border-gray-100 mb-4 flex flex-col overflow-hidden">
                        <div className="bg-[#0859df] text-white p-4 flex items-center justify-between">
                            <div className="flex items-center gap-3">
                                <div className="w-9 h-9 bg-white/20 flex items-center justify-center rounded-full">
                                    <MessageSquareText size={18} />
                                </div>
                                <div>
                                    <h4 className="font-bold text-sm">Behealthy AI Assistant</h4>
                                    <p className="text-[11px] text-blue-100">Always online to help</p>
                                </div>
                            </div>
                            <button onClick={() => setIsChatOpen(false)} className="text-white/80 hover:text-white bg-white/10 p-1.5 rounded-full hover:bg-white/20 transition-colors">
                                <X size={18} />
                            </button>
                        </div>
                        <div className="flex-1 p-5 bg-slate-50 overflow-y-auto">
                            <div className="flex items-end gap-2">
                                <div className="w-8 h-8 rounded-full bg-[#0859df]/10 flex items-center justify-center shrink-0">
                                    <MessageSquareText size={15} className="text-[#0859df]" />
                                </div>
                                <div className="bg-white border border-gray-200 p-3.5 rounded-2xl rounded-bl-sm text-sm text-gray-700 shadow-sm max-w-[85%]">
                                    Hello! 👋 I can help you find prescriptions or book a new appointment.
                                </div>
                            </div>
                        </div>
                        <div className="p-4 bg-white border-t border-gray-100">
                            <div className="flex items-center gap-2 bg-slate-50 border border-gray-200 rounded-full pl-5 pr-1.5 py-1.5 focus-within:ring-2 focus-within:ring-[#0859df]/20 focus-within:border-[#0859df] transition-all overflow-hidden">
                                <input type="text" placeholder="Type your message..." className="flex-1 bg-transparent border-none outline-none text-sm text-gray-700 py-1" />
                                <button className="w-9 h-9 flex items-center justify-center bg-[#0859df] rounded-full text-white hover:bg-blue-700 transition-colors shadow-sm shrink-0">
                                    <Send size={15} />
                                </button>
                            </div>
                        </div>
                    </div>
                )}
                <button
                    onClick={() => setIsChatOpen(!isChatOpen)}
                    className="w-14 h-14 bg-[#0859df] hover:bg-blue-700 text-white rounded-full flex items-center justify-center shadow-xl shadow-blue-500/30 transition-transform active:scale-95"
                >
                    {isChatOpen ? <X size={24} /> : <MessageSquareText size={26} strokeWidth={2} />}
                </button>
            </div>
        </div>
    );
};

export default Prescriptions;
