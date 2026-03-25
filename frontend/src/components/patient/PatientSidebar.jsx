import React from 'react';
import {
    LayoutDashboard, Calendar, FileStack, CreditCard, Store,
    Settings, LogOut, AlertTriangle
} from 'lucide-react';
import { useNavigate, useLocation } from 'react-router-dom';

const PatientSidebar = () => {
    const navigate = useNavigate();
    const location = useLocation();

    const isActive = (path) => location.pathname === path;

    const navItemClass = (path) =>
        `flex items-center gap-3 px-4 py-3 w-full text-left rounded-xl font-medium transition-all text-[14px] ${
            isActive(path)
                ? 'bg-[#f0f4ff] text-blue-700 font-semibold'
                : 'text-gray-500 hover:bg-gray-50 hover:text-gray-900'
        }`;

    return (
        <aside className="w-64 bg-white border-r border-gray-100 flex flex-col justify-between fixed h-full shadow-sm z-20">
            <div>
                {/* Logo */}
                <div className="p-6 flex items-center gap-3 border-b border-gray-100">
                    <div className="bg-blue-600 text-white p-1.5 rounded-lg shadow-sm">
                        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                            <path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
                        </svg>
                    </div>
                    <span className="text-xl font-bold text-gray-900 tracking-tight">Behealthy</span>
                </div>

                {/* Navigation */}
                <nav className="px-4 py-6 space-y-1">
                    <button onClick={() => navigate('/dashboard')} className={navItemClass('/dashboard')}>
                        <LayoutDashboard size={20} /> Dashboard
                    </button>
                    <button onClick={() => navigate('/appointments')} className={navItemClass('/appointments')}>
                        <Calendar size={20} /> Appointments
                    </button>
                    <button onClick={() => navigate('/prescriptions')} className={navItemClass('/prescriptions')}>
                        <FileStack size={20} /> Prescriptions
                    </button>
                    <button onClick={() => navigate('/billing')} className={navItemClass('/billing')}>
                        <CreditCard size={20} /> Billing
                    </button>
                    <button onClick={() => navigate('/pharmacy')} className={navItemClass('/pharmacy')}>
                        <Store size={20} /> Pharmacy
                    </button>
                </nav>

                <div className="px-4 pt-2 space-y-1">
                    <div className="border-t border-gray-100 mb-2" />
                    <button className="flex items-center gap-3 px-4 py-3 w-full text-left rounded-xl font-medium text-gray-500 hover:bg-gray-50 hover:text-gray-900 transition-colors text-[14px]">
                        <Settings size={20} /> Settings
                    </button>
                    <button onClick={() => navigate('/')} className="flex items-center gap-3 px-4 py-3 w-full text-left rounded-xl font-medium text-red-500 hover:bg-red-50 transition-colors text-[14px]">
                        <LogOut size={20} /> Log Out
                    </button>
                </div>
            </div>

            {/* Emergency Button */}
            <div className="p-4 mb-4">
                <button className="w-full bg-[#db2736] hover:bg-red-700 text-white font-extrabold py-4 px-4 rounded-2xl shadow-xl shadow-red-500/30 flex items-center justify-center gap-3 transition-colors tracking-wide text-[14px]">
                    <AlertTriangle size={20} strokeWidth={2.5} />
                    EMERGENCY AMBULANCE
                </button>
            </div>
        </aside>
    );
};

export default PatientSidebar;
