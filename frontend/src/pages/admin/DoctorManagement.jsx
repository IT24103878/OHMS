import React, { useState } from 'react';
import {
    Search, Bell, Settings, CheckCircle, XCircle, Clock,
    User, Stethoscope, Phone, Award, ChevronRight, Loader,
    UserCheck, UserX, AlertTriangle
} from 'lucide-react';
import AdminSidebar from '../../components/admin/AdminSidebar';

const pendingDoctors = [
    {
        id: 'DOC-001',
        fullName: 'Dr. Amara Perera',
        specialization: 'Cardiologist',
        nic: '982345678V',
        contactNumber: '+94 77 234 5678',
        yearsOfExperience: 8,
        licenseNumber: 'SLMC-2018-4521',
        email: 'amara.perera@email.com',
        registeredAt: 'Mar 25, 2026 · 08:42 AM',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Amara&backgroundColor=fce7f3',
    },
    {
        id: 'DOC-002',
        fullName: 'Dr. Roshan Silva',
        specialization: 'Neurologist',
        nic: '901234567V',
        contactNumber: '+94 71 876 5432',
        yearsOfExperience: 12,
        licenseNumber: 'SLMC-2012-8834',
        email: 'roshan.silva@email.com',
        registeredAt: 'Mar 24, 2026 · 04:15 PM',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Roshan&backgroundColor=bbf7d0',
    },
    {
        id: 'DOC-003',
        fullName: 'Dr. Priya Jayawardena',
        specialization: 'Dermatologist',
        nic: '871122334V',
        contactNumber: '+94 76 543 2109',
        yearsOfExperience: 6,
        licenseNumber: 'SLMC-2020-3310',
        email: 'priya.j@email.com',
        registeredAt: 'Mar 23, 2026 · 11:30 AM',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Priya&backgroundColor=e0f2fe',
    },
];

const approvedDoctors = [
    {
        id: 'DOC-A01',
        fullName: 'Dr. Sarah Jenkins',
        specialization: 'Senior Cardiologist',
        nic: '801234567V',
        contactNumber: '+94 77 000 1234',
        yearsOfExperience: 15,
        licenseNumber: 'SLMC-2010-0011',
        email: 'sarah.j@email.com',
        registeredAt: 'Jan 10, 2026',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=Sarah&backgroundColor=e0f2fe',
    },
    {
        id: 'DOC-A02',
        fullName: 'Dr. James Perera',
        specialization: 'Neurologist',
        nic: '852234567V',
        contactNumber: '+94 71 000 5678',
        yearsOfExperience: 10,
        licenseNumber: 'SLMC-2014-7733',
        email: 'james.p@email.com',
        registeredAt: 'Feb 01, 2026',
        avatar: 'https://api.dicebear.com/7.x/notionists/svg?seed=James&backgroundColor=bbf7d0',
    },
];

const Toast = ({ message, type, onClose }) => {
    const colors = {
        success: 'bg-green-600',
        error: 'bg-red-600',
        info: 'bg-blue-600',
    };
    return (
        <div className={`fixed top-6 right-6 z-[100] ${colors[type]} text-white px-5 py-3.5 rounded-xl shadow-xl flex items-center gap-3 font-semibold text-sm animate-in slide-in-from-top-2 duration-300`}>
            {type === 'success' && <CheckCircle size={18} />}
            {type === 'error' && <XCircle size={18} />}
            {message}
            <button onClick={onClose} className="ml-2 text-white/70 hover:text-white"><XCircle size={16} /></button>
        </div>
    );
};

const DoctorManagement = () => {
    const [tab, setTab] = useState('pending');
    const [search, setSearch] = useState('');
    const [doctorList, setDoctorList] = useState(pendingDoctors);
    const [approvedList, setApprovedList] = useState(approvedDoctors);
    const [loadingId, setLoadingId] = useState(null);
    const [toast, setToast] = useState(null);
    const [rejectModal, setRejectModal] = useState(null);
    const [rejectReason, setRejectReason] = useState('');

    const showToast = (message, type = 'success') => {
        setToast({ message, type });
        setTimeout(() => setToast(null), 3500);
    };

    const handleApprove = (doctor) => {
        setLoadingId(doctor.id);
        setTimeout(() => {
            setDoctorList(prev => prev.filter(d => d.id !== doctor.id));
            setApprovedList(prev => [...prev, { ...doctor, approvedAt: 'Just now' }]);
            setLoadingId(null);
            showToast(`Dr. ${doctor.fullName.split(' ').pop()} approved successfully! Email sent.`, 'success');
        }, 1200);
    };

    const openRejectModal = (doctor) => {
        setRejectModal(doctor);
        setRejectReason('');
    };

    const handleReject = () => {
        if (!rejectModal) return;
        setLoadingId(rejectModal.id);
        setTimeout(() => {
            setDoctorList(prev => prev.filter(d => d.id !== rejectModal.id));
            setLoadingId(null);
            setRejectModal(null);
            showToast(`Registration rejected.`, 'error');
        }, 1000);
    };

    const filtered = (tab === 'pending' ? doctorList : approvedList).filter(d =>
        !search ||
        d.fullName.toLowerCase().includes(search.toLowerCase()) ||
        d.specialization.toLowerCase().includes(search.toLowerCase()) ||
        d.licenseNumber.toLowerCase().includes(search.toLowerCase())
    );

    return (
        <div className="min-h-screen bg-[#f4f7fb] font-sans flex">
            <AdminSidebar />

            {/* Toast */}
            {toast && <Toast message={toast.message} type={toast.type} onClose={() => setToast(null)} />}

            {/* Reject Modal */}
            {rejectModal && (
                <div className="fixed inset-0 bg-black/40 backdrop-blur-sm z-50 flex items-center justify-center">
                    <div className="bg-white rounded-2xl p-8 w-[460px] shadow-2xl">
                        <div className="flex items-center gap-3 mb-2">
                            <div className="bg-red-50 text-red-600 p-2 rounded-xl"><AlertTriangle size={20} /></div>
                            <h3 className="text-lg font-bold text-[#0f172a]">Reject Registration</h3>
                        </div>
                        <p className="text-gray-500 text-sm mb-6">You are about to reject <strong>{rejectModal.fullName}</strong>'s registration. Provide an optional reason.</p>
                        <textarea
                            value={rejectReason}
                            onChange={e => setRejectReason(e.target.value)}
                            placeholder="Reason (optional, e.g. License could not be verified)"
                            rows={3}
                            className="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-red-500 resize-none mb-6"
                        />
                        <div className="flex gap-3">
                            <button
                                onClick={() => setRejectModal(null)}
                                className="flex-1 border border-gray-200 text-gray-700 py-3 rounded-xl font-semibold text-sm hover:bg-gray-50 transition-colors"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleReject}
                                disabled={loadingId === rejectModal.id}
                                className="flex-1 bg-red-600 hover:bg-red-700 text-white py-3 rounded-xl font-semibold text-sm transition-colors flex items-center justify-center gap-2 disabled:opacity-60"
                            >
                                {loadingId === rejectModal.id ? <Loader size={16} className="animate-spin" /> : <XCircle size={16} />}
                                Reject
                            </button>
                        </div>
                    </div>
                </div>
            )}

            <div className="flex-1 ml-[280px] flex flex-col min-h-screen">
                {/* Header */}
                <header className="bg-white h-[76px] px-8 flex items-center justify-between border-b border-gray-100 sticky top-0 z-10 shrink-0">
                    <div className="flex items-center gap-4 w-96 relative">
                        <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400" size={18} />
                        <input
                            type="text"
                            placeholder="Search doctors, specialization, license..."
                            value={search}
                            onChange={e => setSearch(e.target.value)}
                            className="w-full bg-[#f4f6fa] rounded-lg pl-11 pr-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:bg-white transition-colors border border-transparent"
                        />
                    </div>
                    <div className="flex items-center gap-4">
                        <button className="p-2 text-gray-500 hover:bg-gray-100 rounded-full bg-gray-50 border border-gray-200 relative">
                            <Bell size={18} />
                            {doctorList.length > 0 && (
                                <span className="absolute -top-1 -right-1 w-4 h-4 bg-red-500 text-white text-[9px] font-black rounded-full flex items-center justify-center border border-white">
                                    {doctorList.length}
                                </span>
                            )}
                        </button>
                        <button className="p-2 text-gray-500 hover:bg-gray-100 rounded-full bg-gray-50 border border-gray-200">
                            <Settings size={18} />
                        </button>
                        <div className="w-9 h-9 bg-teal-100 rounded-full overflow-hidden border border-teal-200 ml-2">
                            <img src="https://api.dicebear.com/7.x/notionists/svg?seed=Sarah&backgroundColor=ccfbf1" alt="Admin" className="w-full h-full object-cover" />
                        </div>
                    </div>
                </header>

                <main className="p-10 max-w-[1300px] w-full mx-auto flex-1">
                    {/* Page Header */}
                    <div className="mb-8">
                        <h1 className="text-3xl font-extrabold text-[#0f172a] tracking-tight mb-1">Doctor Management</h1>
                        <p className="text-gray-500 font-medium text-[15px]">Review pending registrations and manage active doctors.</p>
                    </div>

                    {/* Stats */}
                    <div className="grid grid-cols-3 gap-6 mb-8">
                        <div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-sm flex items-center gap-4">
                            <div className="bg-amber-50 text-amber-600 p-3 rounded-xl"><Clock size={22} /></div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-wider">Pending Approval</p>
                                <p className="text-3xl font-black text-[#0f172a]">{doctorList.length}</p>
                            </div>
                        </div>
                        <div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-sm flex items-center gap-4">
                            <div className="bg-green-50 text-green-600 p-3 rounded-xl"><UserCheck size={22} /></div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-wider">Approved Doctors</p>
                                <p className="text-3xl font-black text-[#0f172a]">{approvedList.length}</p>
                            </div>
                        </div>
                        <div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-sm flex items-center gap-4">
                            <div className="bg-blue-50 text-blue-600 p-3 rounded-xl"><Stethoscope size={22} /></div>
                            <div>
                                <p className="text-xs font-bold text-gray-400 uppercase tracking-wider">Total Registered</p>
                                <p className="text-3xl font-black text-[#0f172a]">{doctorList.length + approvedList.length}</p>
                            </div>
                        </div>
                    </div>

                    {/* Tabs */}
                    <div className="flex gap-1 bg-gray-100 p-1 rounded-xl w-max mb-8">
                        {[
                            { key: 'pending', label: 'Pending Approvals', icon: Clock, count: doctorList.length },
                            { key: 'approved', label: 'Approved Doctors', icon: CheckCircle, count: approvedList.length },
                        ].map(t => (
                            <button
                                key={t.key}
                                onClick={() => setTab(t.key)}
                                className={`flex items-center gap-2 px-5 py-2.5 rounded-lg font-semibold text-sm transition-all ${
                                    tab === t.key ? 'bg-white text-[#0f172a] shadow-sm' : 'text-gray-500 hover:text-gray-700'
                                }`}
                            >
                                <t.icon size={16} />
                                {t.label}
                                {t.count > 0 && (
                                    <span className={`text-[11px] font-black px-2 py-0.5 rounded-full ${
                                        t.key === 'pending' && t.count > 0 ? 'bg-amber-100 text-amber-700' : 'bg-gray-100 text-gray-600'
                                    }`}>{t.count}</span>
                                )}
                            </button>
                        ))}
                    </div>

                    {/* Doctor Cards */}
                    {filtered.length === 0 ? (
                        <div className="bg-white rounded-2xl p-16 text-center border border-gray-100">
                            <UserCheck size={48} className="text-gray-200 mx-auto mb-4" />
                            <p className="font-bold text-gray-400 text-lg">No doctors found</p>
                            <p className="text-gray-400 text-sm mt-1">
                                {tab === 'pending' ? 'No pending registrations at this time.' : 'No approved doctors match your search.'}
                            </p>
                        </div>
                    ) : (
                        <div className="space-y-4">
                            {filtered.map(doc => (
                                <div key={doc.id} className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 hover:shadow-md transition-shadow">
                                    <div className="flex items-start justify-between">
                                        {/* Left info */}
                                        <div className="flex items-start gap-4">
                                            <div className="w-16 h-16 bg-blue-50 rounded-xl overflow-hidden shrink-0">
                                                <img src={doc.avatar} alt={doc.fullName} className="w-full h-full object-cover" />
                                            </div>
                                            <div>
                                                <div className="flex items-center gap-2 mb-0.5">
                                                    <h3 className="font-bold text-[#0f172a] text-lg">{doc.fullName}</h3>
                                                    {tab === 'pending' && (
                                                        <span className="bg-amber-50 text-amber-700 border border-amber-100 text-[11px] font-bold px-2.5 py-0.5 rounded-full flex items-center gap-1">
                                                            <Clock size={10} /> Pending
                                                        </span>
                                                    )}
                                                    {tab === 'approved' && (
                                                        <span className="bg-green-50 text-green-700 border border-green-100 text-[11px] font-bold px-2.5 py-0.5 rounded-full flex items-center gap-1">
                                                            <CheckCircle size={10} /> Approved
                                                        </span>
                                                    )}
                                                </div>
                                                <p className="text-blue-600 text-sm font-semibold mb-3">{doc.specialization}</p>

                                                <div className="grid grid-cols-2 gap-x-8 gap-y-1.5 text-sm">
                                                    <div className="flex items-center gap-2 text-gray-500">
                                                        <User size={13} className="text-gray-400" />
                                                        <span className="font-medium">NIC:</span>
                                                        <span className="font-semibold text-[#0f172a]">{doc.nic}</span>
                                                    </div>
                                                    <div className="flex items-center gap-2 text-gray-500">
                                                        <Phone size={13} className="text-gray-400" />
                                                        <span className="font-semibold text-[#0f172a]">{doc.contactNumber}</span>
                                                    </div>
                                                    <div className="flex items-center gap-2 text-gray-500">
                                                        <Award size={13} className="text-gray-400" />
                                                        <span className="font-medium">License:</span>
                                                        <span className="font-semibold text-[#0f172a]">{doc.licenseNumber}</span>
                                                    </div>
                                                    <div className="flex items-center gap-2 text-gray-500">
                                                        <Stethoscope size={13} className="text-gray-400" />
                                                        <span className="font-semibold text-[#0f172a]">{doc.yearsOfExperience} yrs experience</span>
                                                    </div>
                                                </div>

                                                <p className="text-xs text-gray-400 font-medium mt-3">
                                                    Registered: {doc.registeredAt}
                                                </p>
                                            </div>
                                        </div>

                                        {/* Right actions */}
                                        <div className="flex items-center gap-3 shrink-0 mt-1">
                                            {tab === 'pending' && (
                                                <>
                                                    <button
                                                        onClick={() => openRejectModal(doc)}
                                                        disabled={loadingId === doc.id}
                                                        className="flex items-center gap-2 px-5 py-2.5 border border-red-200 text-red-600 bg-red-50 hover:bg-red-100 rounded-xl font-semibold text-sm transition-colors disabled:opacity-50"
                                                    >
                                                        <UserX size={16} /> Reject
                                                    </button>
                                                    <button
                                                        onClick={() => handleApprove(doc)}
                                                        disabled={loadingId === doc.id}
                                                        className="flex items-center gap-2 px-5 py-2.5 bg-green-600 hover:bg-green-700 text-white rounded-xl font-semibold text-sm transition-colors shadow-sm disabled:opacity-60"
                                                    >
                                                        {loadingId === doc.id
                                                            ? <Loader size={16} className="animate-spin" />
                                                            : <UserCheck size={16} />
                                                        }
                                                        Approve
                                                    </button>
                                                </>
                                            )}
                                            {tab === 'approved' && (
                                                <button className="p-2.5 text-gray-400 hover:text-gray-700 border border-gray-200 rounded-xl hover:bg-gray-50 transition-colors">
                                                    <ChevronRight size={18} />
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}
                </main>
            </div>
        </div>
    );
};

export default DoctorManagement;
