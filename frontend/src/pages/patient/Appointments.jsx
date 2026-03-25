import React, { useState } from 'react';
import {
    Calendar, Search, Bell, Clock, CheckCircle, XCircle,
    AlertCircle, ChevronRight, Filter, ScanLine, User,
    MapPin, Stethoscope, MessageSquareText, X, Send
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import PatientSidebar from '../../components/patient/PatientSidebar';

const statusConfig = {
    UPCOMING: { label: 'Upcoming', style: 'bg-blue-50 text-blue-700 border border-blue-100', icon: Clock },
    CONFIRMED: { label: 'Confirmed', style: 'bg-green-50 text-green-700 border border-green-100', icon: CheckCircle },
    COMPLETED: { label: 'Completed', style: 'bg-gray-100 text-gray-600 border border-gray-200', icon: CheckCircle },
    CANCELLED: { label: 'Cancelled', style: 'bg-red-50 text-red-600 border border-red-100', icon: XCircle },
    WAITING: { label: 'Waiting', style: 'bg-amber-50 text-amber-700 border border-amber-100', icon: AlertCircle },
};

const appointments = [
    {
        id: 'APT-001',
        ticket: '#A-124',
        doctor: 'Dr. Sarah Jenkins',
        specialization: 'Senior Cardiologist',
        date: 'Oct 24, 2026',
        time: '10:30 AM',
        room: 'Room 402',
        status: 'CONFIRMED',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Sarah&backgroundColor=e0f2fe',
        estimatedWait: '~12 mins',
        queuePosition: 2,
    },
    {
        id: 'APT-002',
        ticket: '#B-088',
        doctor: 'Dr. James Perera',
        specialization: 'Neurologist',
        date: 'Nov 02, 2026',
        time: '02:00 PM',
        room: 'Room 310',
        status: 'UPCOMING',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=James&backgroundColor=bbf7d0',
        estimatedWait: null,
        queuePosition: null,
    },
    {
        id: 'APT-003',
        ticket: '#C-043',
        doctor: 'Dr. Nina Silva',
        specialization: 'Dermatologist',
        date: 'Sep 15, 2026',
        time: '09:00 AM',
        room: 'Room 105',
        status: 'COMPLETED',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Nina&backgroundColor=fce7f3',
        estimatedWait: null,
        queuePosition: null,
    },
    {
        id: 'APT-004',
        ticket: '#A-067',
        doctor: 'Dr. Ravi Kumara',
        specialization: 'Orthopedic Surgeon',
        date: 'Oct 10, 2026',
        time: '11:00 AM',
        room: 'Room 208',
        status: 'CANCELLED',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Ravi&backgroundColor=fef9c3',
        estimatedWait: null,
        queuePosition: null,
    },
];

const Appointments = () => {
    const navigate = useNavigate();
    const [search, setSearch] = useState('');
    const [filter, setFilter] = useState('ALL');
    const [isChatOpen, setIsChatOpen] = useState(false);
    const [chatInput, setChatInput] = useState('');

    const filters = ['ALL', 'UPCOMING', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'WAITING'];

    const filtered = appointments.filter(a => {
        const matchFilter = filter === 'ALL' || a.status === filter;
        const matchSearch = !search ||
            a.doctor.toLowerCase().includes(search.toLowerCase()) ||
            a.ticket.toLowerCase().includes(search.toLowerCase()) ||
            a.specialization.toLowerCase().includes(search.toLowerCase());
        return matchFilter && matchSearch;
    });

    const active = appointments.find(a => a.status === 'CONFIRMED');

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
                            placeholder="Search by doctor, ticket, specialization..."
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

                <main className="p-8 max-w-[1200px] mx-auto">
                    {/* Page title */}
                    <div className="mb-8">
                        <h1 className="text-3xl font-extrabold text-[#0f172a] tracking-tight mb-1">My Appointments</h1>
                        <p className="text-gray-500 font-medium text-[15px]">View and manage all your consultations.</p>
                    </div>

                    {/* Active Queue Card */}
                    {active && (
                        <div className="bg-[#1e293b] rounded-2xl p-6 text-white mb-8 shadow-lg relative overflow-hidden">
                            <div className="absolute -right-8 -top-8 w-40 h-40 bg-blue-500/10 rounded-full blur-2xl" />
                            <div className="flex items-center justify-between relative z-10">
                                <div>
                                    <p className="text-slate-400 text-xs font-bold uppercase tracking-widest mb-1">Active — Live Queue</p>
                                    <h3 className="text-4xl font-black tracking-tight mb-2">{active.ticket}</h3>
                                    <p className="text-slate-300 text-sm font-medium">{active.doctor} · {active.specialization}</p>
                                    <p className="text-slate-400 text-xs mt-1">{active.date} at {active.time} · {active.room}</p>
                                </div>
                                <div className="text-right">
                                    <div className="bg-white/10 p-3 rounded-xl mb-3 backdrop-blur-sm">
                                        <ScanLine size={28} className="text-white/80" />
                                    </div>
                                    <p className="text-slate-400 text-xs font-medium">{active.queuePosition} people ahead</p>
                                    <p className="font-bold text-lg">{active.estimatedWait}</p>
                                </div>
                            </div>
                        </div>
                    )}

                    {/* Filter Pills */}
                    <div className="flex items-center gap-2 mb-6 flex-wrap">
                        <Filter size={16} className="text-gray-400 mr-1" />
                        {filters.map(f => (
                            <button
                                key={f}
                                onClick={() => setFilter(f)}
                                className={`px-4 py-1.5 rounded-full text-xs font-bold transition-all ${
                                    filter === f
                                        ? 'bg-[#0f172a] text-white shadow-sm'
                                        : 'bg-white text-gray-500 border border-gray-200 hover:border-gray-300'
                                }`}
                            >
                                {f === 'ALL' ? 'All' : statusConfig[f]?.label || f}
                            </button>
                        ))}
                    </div>

                    {/* Appointments List */}
                    <div className="space-y-4">
                        {filtered.length === 0 ? (
                            <div className="bg-white rounded-2xl p-12 text-center border border-gray-100">
                                <Calendar size={40} className="text-gray-200 mx-auto mb-3" />
                                <p className="font-bold text-gray-400">No appointments found</p>
                            </div>
                        ) : filtered.map(apt => {
                            const cfg = statusConfig[apt.status] || statusConfig.UPCOMING;
                            const StatusIcon = cfg.icon;
                            return (
                                <div key={apt.id} className="bg-white rounded-2xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
                                    <div className="flex items-center justify-between">
                                        <div className="flex items-center gap-4">
                                            <div className="w-14 h-14 bg-blue-50 rounded-xl overflow-hidden shrink-0">
                                                <img src={apt.avatar} alt={apt.doctor} className="w-full h-full object-cover" />
                                            </div>
                                            <div>
                                                <div className="flex items-center gap-2 mb-0.5">
                                                    <h3 className="font-bold text-[#0f172a] text-base">{apt.doctor}</h3>
                                                    <span className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-bold ${cfg.style}`}>
                                                        <StatusIcon size={11} />
                                                        {cfg.label}
                                                    </span>
                                                </div>
                                                <p className="text-blue-600 text-sm font-medium">{apt.specialization}</p>
                                                <div className="flex items-center gap-4 text-xs font-semibold text-gray-400 mt-1.5">
                                                    <span className="flex items-center gap-1.5">
                                                        <Calendar size={12} /> {apt.date}
                                                    </span>
                                                    <span className="flex items-center gap-1.5">
                                                        <Clock size={12} /> {apt.time}
                                                    </span>
                                                    <span className="flex items-center gap-1.5">
                                                        <MapPin size={12} /> {apt.room}
                                                    </span>
                                                </div>
                                            </div>
                                        </div>

                                        <div className="flex items-center gap-3">
                                            <div className="text-right mr-4">
                                                <p className="text-[10px] font-bold text-gray-400 uppercase tracking-widest mb-1">Ticket</p>
                                                <p className="text-lg font-black text-[#0f172a]">{apt.ticket}</p>
                                            </div>
                                            {apt.status === 'UPCOMING' && (
                                                <button className="bg-[#0f172a] text-white px-5 py-2.5 rounded-xl font-semibold text-sm shadow-sm hover:bg-slate-800 transition-colors flex items-center gap-2">
                                                    <CheckCircle size={15} /> Confirm
                                                </button>
                                            )}
                                            {apt.status === 'CONFIRMED' && (
                                                <button className="bg-blue-600 text-white px-5 py-2.5 rounded-xl font-semibold text-sm shadow-sm hover:bg-blue-700 transition-colors flex items-center gap-2">
                                                    <ScanLine size={15} /> Live Queue
                                                </button>
                                            )}
                                            <button className="p-2.5 text-gray-400 hover:text-gray-700 border border-gray-200 rounded-xl hover:bg-gray-50 transition-colors">
                                                <ChevronRight size={18} />
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            );
                        })}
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
                        <div className="flex-1 p-5 bg-slate-50 overflow-y-auto space-y-4">
                            <div className="flex items-end gap-2">
                                <div className="w-8 h-8 rounded-full bg-[#0859df]/10 flex items-center justify-center shrink-0">
                                    <MessageSquareText size={15} className="text-[#0859df]" />
                                </div>
                                <div className="bg-white border border-gray-200 p-3.5 rounded-2xl rounded-bl-sm text-sm text-gray-700 shadow-sm max-w-[85%]">
                                    Hello Alex! 👋 I can help you book appointments, check your ticket number, or view your schedule.
                                </div>
                            </div>
                        </div>
                        <div className="p-4 bg-white border-t border-gray-100">
                            <div className="flex items-center gap-2 bg-slate-50 border border-gray-200 rounded-full pl-5 pr-1.5 py-1.5 focus-within:ring-2 focus-within:ring-[#0859df]/20 focus-within:border-[#0859df] transition-all overflow-hidden">
                                <input
                                    type="text"
                                    placeholder="Type your message..."
                                    value={chatInput}
                                    onChange={e => setChatInput(e.target.value)}
                                    className="flex-1 bg-transparent border-none outline-none text-sm text-gray-700 py-1"
                                />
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

export default Appointments;
