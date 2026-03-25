import React from 'react';
import {
    Search, Bell, Settings, Filter, Users,
    AlertTriangle, CheckCircle, Eye, Edit2, UserPlus
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import AdminSidebar from '../../components/admin/AdminSidebar';

const PatientDirectory = () => {
    const navigate = useNavigate();

    const patients = [
        { id: '#PT-8832', initials: 'AJ', bg: 'bg-blue-100 text-blue-600', name: 'Alice Johnson', age: '34 / Female', date: 'Oct 24, 2026', status: 'Stable', statusStyle: 'bg-green-100 text-green-700' },
        { id: '#PT-7721', initials: 'BS', bg: 'bg-blue-100 text-blue-600', name: 'Bob Smith', age: '52 / Male', date: 'Oct 22, 2026', status: 'Critical', statusStyle: 'bg-red-100 text-red-700' },
        { id: '#PT-6540', initials: 'CD', bg: 'bg-blue-100 text-blue-600', name: 'Charlie Davis', age: '28 / Male', date: 'Oct 21, 2026', status: 'Recovering', statusStyle: 'bg-blue-100 text-blue-700' },
    ];

    return (
        <div className="min-h-screen bg-[#f4f7fa] font-sans flex">
            <AdminSidebar />

            <div className="flex-1 ml-[280px] flex flex-col min-h-screen">
                {/* Header */}
                <header className="bg-white border-b border-gray-100 px-8 py-4 flex items-center justify-between shadow-sm shrink-0 sticky top-0 z-10">
                    <div className="flex items-center gap-2">
                        <div className="bg-blue-600 text-white p-1 rounded-md">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" /></svg>
                        </div>
                        <span className="text-xl font-bold text-gray-900 tracking-tight">Behealthy</span>
                    </div>

                    <div className="flex items-center gap-5 border-l border-gray-100 pl-6">
                        <button className="p-2 text-gray-400 hover:bg-gray-100 rounded-full border border-gray-200 shadow-sm bg-gray-50 relative">
                            <Bell size={18} />
                        </button>
                        <button className="p-2 text-gray-400 hover:bg-gray-100 rounded-full border border-gray-200 shadow-sm bg-gray-50">
                            <Settings size={18} />
                        </button>
                        <div className="flex items-center gap-3 cursor-pointer ml-2">
                            <div className="text-right hidden sm:block">
                                <h4 className="font-bold text-gray-900 text-sm leading-tight">Dr. Sarah Wilson</h4>
                                <p className="text-[11px] text-gray-500 font-medium">Chief Medical Officer</p>
                            </div>
                            <div className="w-10 h-10 rounded-full overflow-hidden border border-gray-200 bg-teal-50">
                                <img src="https://api.dicebear.com/7.x/notionists/svg?seed=Sarah&backgroundColor=ccfbf1" alt="Dr" className="w-full h-full object-cover" />
                            </div>
                        </div>
                    </div>
                </header>

                {/* Main Content */}
                <main className="flex-1 w-full max-w-[1200px] mx-auto p-8 flex flex-col gap-6">

                    {/* Title & Actions */}
                    <div className="flex items-start justify-between">
                        <div>
                            <h1 className="text-4xl font-extrabold text-[#0f172a] tracking-tight mb-2">Patient Directory</h1>
                            <p className="text-gray-500 font-medium text-[15px]">Central database for managing medical records and patient status</p>
                        </div>
                        <button className="bg-[#0a2540] hover:bg-[#061626] text-white px-5 py-3.5 rounded-xl font-semibold flex items-center gap-2 shadow-sm transition-colors text-[15px]">
                            <UserPlus size={18} /> Register New Patient
                        </button>
                    </div>

                    {/* Filters Row */}
                    <div className="flex items-center gap-4 mt-2">
                        <div className="flex-1 relative">
                            <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400" size={18} />
                            <input
                                type="text"
                                placeholder="Search by name, patient ID, or diagnostic condition..."
                                className="w-full bg-white border border-gray-200 rounded-xl pl-11 pr-4 py-3.5 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 shadow-sm text-sm"
                            />
                        </div>
                        <button className="bg-[#e4efff] text-blue-700 px-5 py-3.5 rounded-xl font-bold flex items-center gap-2 text-sm shadow-sm hover:bg-blue-100 transition-colors">
                            All Categories <span className="text-[10px]">▼</span>
                        </button>
                        <button className="bg-white border border-gray-200 px-5 py-3.5 rounded-xl text-gray-700 font-bold flex items-center gap-2 text-sm shadow-sm hover:bg-gray-50 transition-colors">
                            Inpatient <span className="text-[10px] text-gray-400">▼</span>
                        </button>
                        <button className="bg-white border border-gray-200 px-5 py-3.5 rounded-xl text-gray-700 font-bold flex items-center gap-2 text-sm shadow-sm hover:bg-gray-50 transition-colors">
                            Emergency <span className="text-[10px] text-gray-400">▼</span>
                        </button>
                        <button className="bg-white border border-gray-200 p-3.5 rounded-xl text-gray-600 shadow-sm hover:bg-gray-50">
                            <Filter size={18} />
                        </button>
                    </div>

                    {/* Table Area */}
                    <div className="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden flex flex-col">
                        <div className="overflow-x-auto">
                            <table className="w-full text-left border-collapse">
                                <thead>
                                    <tr className="border-b border-gray-100">
                                        <th className="py-4 px-6 text-xs font-bold text-gray-400 uppercase tracking-widest bg-gray-50/50">Patient ID</th>
                                        <th className="py-4 px-6 text-xs font-bold text-gray-400 uppercase tracking-widest bg-gray-50/50">Full Name</th>
                                        <th className="py-4 px-6 text-xs font-bold text-gray-400 uppercase tracking-widest bg-gray-50/50">Age/Gender</th>
                                        <th className="py-4 px-6 text-xs font-bold text-gray-400 uppercase tracking-widest bg-gray-50/50">Last Visit</th>
                                        <th className="py-4 px-6 text-xs font-bold text-gray-400 uppercase tracking-widest bg-gray-50/50 text-center">Status</th>
                                        <th className="py-4 px-6 text-xs font-bold text-gray-400 uppercase tracking-widest bg-gray-50/50 text-right">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {patients.map((p, idx) => (
                                        <tr key={idx} className="border-b border-gray-50 hover:bg-gray-50/50 transition-colors flex-[1]">
                                            <td className="py-5 px-6 font-bold text-blue-600 text-sm whitespace-nowrap">{p.id}</td>
                                            <td className="py-5 px-6">
                                                <div className="flex items-center gap-3">
                                                    <div className={`w-8 h-8 rounded-full ${p.bg} flex items-center justify-center text-xs font-extrabold`}>
                                                        {p.initials}
                                                    </div>
                                                    <span className="font-bold text-[#0f172a] text-[15px]">{p.name}</span>
                                                </div>
                                            </td>
                                            <td className="py-5 px-6 text-gray-500 font-medium text-sm whitespace-nowrap">{p.age}</td>
                                            <td className="py-5 px-6 text-gray-500 font-medium text-sm whitespace-nowrap">{p.date}</td>
                                            <td className="py-5 px-6 text-center">
                                                <span className={`inline-block px-3 py-1 font-bold text-[11px] uppercase tracking-wider rounded-full ${p.statusStyle}`}>
                                                    {p.status}
                                                </span>
                                            </td>
                                            <td className="py-5 px-6 text-right">
                                                <div className="flex justify-end gap-3 text-gray-400">
                                                    <button className="hover:text-blue-600 transition-colors"><Eye size={18} /></button>
                                                    <button className="hover:text-amber-600 transition-colors"><Edit2 size={18} /></button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        {/* Pagination Footer */}
                        <div className="border-t border-gray-100 p-4 px-6 flex items-center justify-between">
                            <span className="text-gray-500 font-medium text-sm">Showing 1 to 5 of 1,240 patients</span>
                            <div className="flex items-center gap-2">
                                <button className="px-4 py-2 border border-gray-200 text-gray-500 font-semibold text-sm rounded-lg hover:bg-gray-50">Previous</button>
                                <button className="w-10 h-10 bg-[#0a2540] text-white font-bold text-sm rounded-lg flex items-center justify-center shadow-sm">1</button>
                                <button className="w-10 h-10 bg-white border border-gray-200 text-gray-700 font-bold text-sm rounded-lg flex items-center justify-center hover:bg-gray-50">2</button>
                                <button className="w-10 h-10 bg-white border border-gray-200 text-gray-700 font-bold text-sm rounded-lg flex items-center justify-center hover:bg-gray-50">3</button>
                                <button className="px-4 py-2 border border-gray-200 text-gray-700 font-semibold text-sm rounded-lg hover:bg-gray-50">Next</button>
                            </div>
                        </div>
                    </div>

                    {/* Bottom Stats */}
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-2 pb-10">
                        <div className="bg-white p-6 rounded-2xl border border-gray-200 shadow-sm flex items-center gap-5 slide-in">
                            <div className="bg-[#eef4ff] text-blue-600 p-4 rounded-xl">
                                <Users size={24} />
                            </div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">Total</p>
                                <h3 className="text-3xl font-black text-[#0f172a] tracking-tight">452</h3>
                            </div>
                        </div>

                        <div className="bg-white p-6 rounded-2xl border border-gray-200 shadow-sm flex items-center gap-5 slide-in" style={{ animationDelay: '50ms' }}>
                            <div className="bg-red-50 text-red-600 p-4 rounded-xl">
                                <AlertTriangle size={24} />
                            </div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">Critical Cases</p>
                                <h3 className="text-3xl font-black text-[#0f172a] tracking-tight">12</h3>
                            </div>
                        </div>

                        <div className="bg-white p-6 rounded-2xl border border-gray-200 shadow-sm flex items-center gap-5 slide-in" style={{ animationDelay: '100ms' }}>
                            <div className="bg-green-50 text-green-600 p-4 rounded-xl">
                                <CheckCircle size={24} />
                            </div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">Available Rooms</p>
                                <h3 className="text-3xl font-black text-[#0f172a] tracking-tight">84</h3>
                            </div>
                        </div>
                    </div>

                </main>
            </div>
        </div >
    );
};

export default PatientDirectory;
