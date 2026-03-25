import React from 'react';
import {
    Bell, User, Search, Star, Calendar,
    HeartPulse, Baby, Activity, Brain, Droplets, Eye,
    Users, CalendarPlus
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const Specializations = () => {
    const navigate = useNavigate();

    const handleBook = () => {
        // Navigate to dashboard after booking to show the flow
        navigate('/dashboard');
    };

    const specializations = [
        {
            id: 1,
            name: 'Cardiology',
            desc: 'Heart health, hypertension, and cardiovascular diseases.',
            availability: 'AVAILABLE TODAY',
            badgeColor: 'bg-green-50 text-green-700',
            count: '12 Specialists Available',
            icon: <HeartPulse className="text-red-500" size={24} />,
            iconBg: 'bg-red-50'
        },
        {
            id: 2,
            name: 'Pediatrics',
            desc: 'Medical care for infants, children, and adolescents.',
            availability: 'TOMORROW: 09:00 AM',
            badgeColor: 'bg-gray-100 text-gray-700',
            count: '8 Specialists Available',
            icon: <Baby className="text-blue-500" size={24} />,
            iconBg: 'bg-blue-50'
        },
        {
            id: 3,
            name: 'Orthopedics',
            desc: 'Treatment of the musculoskeletal system and injuries.',
            availability: 'AVAILABLE TODAY',
            badgeColor: 'bg-green-50 text-green-700',
            count: '15 Specialists Available',
            icon: <Activity className="text-orange-500" size={24} />,
            iconBg: 'bg-orange-50'
        },
        {
            id: 4,
            name: 'Neurology',
            desc: 'Disorders of the nervous system and brain functions.',
            availability: 'NEXT: WED, OCT 25',
            badgeColor: 'bg-amber-50 text-amber-600',
            count: '6 Specialists Available',
            icon: <Brain className="text-purple-500" size={24} />,
            iconBg: 'bg-purple-50'
        },
        {
            id: 5,
            name: 'Dermatology',
            desc: 'Diagnosis and treatment of skin, hair, and nail disorders.',
            availability: 'AVAILABLE TODAY',
            badgeColor: 'bg-green-50 text-green-700',
            count: '9 Specialists Available',
            icon: <Droplets className="text-pink-500" size={24} />,
            iconBg: 'bg-pink-50'
        },
        {
            id: 6,
            name: 'ENT',
            desc: 'Comprehensive eye care and vision correction surgeries.',
            availability: 'NEXT: TODAY 4:00 PM',
            badgeColor: 'bg-gray-100 text-gray-700',
            count: '11 Specialists Available',
            icon: <Eye className="text-teal-500" size={24} />,
            iconBg: 'bg-teal-50'
        }
    ];

    return (
        <div className="min-h-screen bg-[#f8f9fa] font-sans pb-16">
            {/* Header */}
            <header className="bg-white border-b border-gray-100 px-8 py-4 flex items-center justify-between shadow-sm sticky top-0 z-10">
                <div className="flex items-center gap-3">
                    <div className="bg-blue-50 text-blue-600 p-2 rounded-lg">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" /></svg>
                    </div>
                    <span className="text-xl font-bold text-[#0f172a] uppercase tracking-wide">Behealthy Portal</span>
                </div>
                <div className="flex items-center gap-4">
                    <button className="p-2 text-gray-500 hover:bg-gray-100 rounded-full transition-colors relative">
                        <Bell size={20} />
                        <span className="absolute top-1.5 right-1.5 w-2 h-2 bg-red-500 rounded-full"></span>
                    </button>
                    <button className="p-2 text-gray-500 hover:bg-gray-100 rounded-full transition-colors bg-gray-50">
                        <User size={20} />
                    </button>
                </div>
            </header>

            {/* Main Content */}
            <main className="max-w-6xl mx-auto px-4 mt-12">
                <div className="mb-10">
                    <h1 className="text-4xl font-extrabold text-[#0f172a] mb-2 tracking-tight">Medical Specializations</h1>
                    <p className="text-gray-500 text-lg">Find and book appointments with our world-class specialists</p>
                </div>

                {/* Filters */}
                <div className="flex flex-col md:flex-row items-center gap-4 mb-10">
                    <div className="flex-1 w-full relative">
                        <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400" size={20} />
                        <input
                            type="text"
                            placeholder="Search specializations (e.g. Cardiology, Skin...)"
                            className="w-full bg-white border border-gray-200 rounded-xl pl-12 pr-4 py-3.5 focus:outline-none focus:ring-2 focus:ring-blue-500 shadow-sm"
                        />
                    </div>
                    <div className="flex items-center gap-3 w-full md:w-auto">
                        <button className="bg-[#0f172a] text-white px-6 py-3.5 rounded-xl font-medium shadow-sm hover:bg-slate-800 transition-colors">
                            All
                        </button>
                        <button className="bg-white text-gray-700 px-6 py-3.5 rounded-xl font-medium border border-gray-200 shadow-sm hover:bg-gray-50 flex items-center gap-2 transition-colors">
                            <Star size={18} /> Top Rated
                        </button>
                        <button className="bg-white text-gray-700 px-6 py-3.5 rounded-xl font-medium border border-gray-200 shadow-sm hover:bg-gray-50 flex items-center gap-2 transition-colors">
                            <Calendar size={18} /> Available Today
                        </button>
                    </div>
                </div>

                {/* Cards Grid */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {specializations.map((spec) => (
                        <div key={spec.id} className="bg-white rounded-2xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow flex flex-col h-full">

                            <div className="flex justify-between items-start mb-6">
                                <div className={`p-4 rounded-xl ${spec.iconBg}`}>
                                    {spec.icon}
                                </div>
                                <span className={`text-xs font-bold px-3 py-1.5 rounded-md ${spec.badgeColor}`}>
                                    {spec.availability}
                                </span>
                            </div>

                            <h3 className="text-xl font-bold text-[#0f172a] mb-2">{spec.name}</h3>
                            <p className="text-gray-500 text-sm mb-6 flex-1 line-clamp-2">
                                {spec.desc}
                            </p>

                            <div className="flex items-center gap-2 text-sm text-gray-500 font-medium mb-6">
                                <Users size={16} />
                                {spec.count}
                            </div>

                            <button
                                onClick={handleBook}
                                className="w-full bg-[#f4f6fa] hover:bg-[#e2e8f0] text-[#0f172a] font-semibold py-3.5 rounded-xl flex items-center justify-center gap-2 transition-colors"
                            >
                                Book an appointment <CalendarPlus size={18} />
                            </button>
                        </div>
                    ))}
                </div>

                {/* Bottom Banner */}
                <div className="mt-16 bg-[#f3f4f6] rounded-2xl p-8 flex flex-col md:flex-row items-center justify-between border border-gray-200">
                    <div className="mb-6 md:mb-0 max-w-lg">
                        <h3 className="text-xl font-bold text-[#0f172a] mb-2">Can't find what you're looking for?</h3>
                        <p className="text-gray-500">
                            Our 24/7 help desk can assist you with general inquiries or guide you to the right department.
                        </p>
                    </div>
                    <div className="flex items-center gap-4 w-full md:w-auto">
                        <button className="flex-1 md:flex-none bg-white font-semibold text-[#0f172a] px-6 py-3.5 rounded-xl border border-gray-300 hover:bg-gray-50 transition-colors">
                            Chat with Support
                        </button>
                        <button className="flex-1 md:flex-none bg-red-600 font-semibold text-white px-6 py-3.5 rounded-xl hover:bg-red-700 transition-colors shadow-sm shadow-red-500/30">
                            Call Emergency
                        </button>
                    </div>
                </div>

            </main>
        </div>
    );
};

export default Specializations;
