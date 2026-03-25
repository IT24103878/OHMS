import React from 'react';
import { useNavigate } from 'react-router-dom';
import adminImage from '../../assets/Admin-bro 1.png';

const AdminLogin = () => {
    const navigate = useNavigate();

    const handleLogin = (e) => {
        e.preventDefault();
        // Route to the dashboard for admin
        navigate('/admin/dashboard');
    };

    return (
        <div className="flex min-h-screen bg-white font-sans">
            {/* Left side Form */}
            <div className="flex flex-col flex-1 px-12 py-16 lg:px-24">
                <div className="flex-1 max-w-md w-full mx-auto justify-center flex flex-col pt-12">
                    <h1 className="text-5xl font-bold mb-4 text-black tracking-tight" style={{ letterSpacing: '-0.03em' }}>Employee Login</h1>
                    <p className="text-gray-600 mb-12 text-lg">Be healthy</p>

                    <form onSubmit={handleLogin} className="space-y-6">
                        <div>
                            <label className="block text-sm font-semibold text-gray-900 mb-2">EID</label>
                            <input
                                type="text"
                                placeholder="123456789012"
                                className="w-full border border-gray-200 rounded-lg px-4 py-3.5 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-colors"
                                required
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-semibold text-gray-900 mb-2">Password</label>
                            <input
                                type="password"
                                placeholder="0712345678"
                                className="w-full border border-gray-200 rounded-lg px-4 py-3.5 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-colors"
                                required
                            />
                        </div>

                        <div className="pt-2">
                            <button
                                type="submit"
                                className="w-full bg-black text-white py-3.5 rounded-lg font-medium hover:bg-gray-800 transition-colors"
                            >
                                Log in
                            </button>
                        </div>

                        <div className="text-right">
                            <a href="#" className="text-black font-semibold hover:underline text-sm">
                                Forget password
                            </a>
                        </div>
                    </form>
                </div>

                {/* Footer */}
                <div className="border-t border-gray-100 pt-8 mt-12 w-full max-w-md mx-auto">
                    <h3 className="text-lg font-medium text-gray-900 mb-6">Contact us</h3>
                    <div className="space-y-4 text-sm text-gray-600">
                        <div className="grid grid-cols-[80px_1fr]">
                            <span className="font-medium">Email</span>
                            <span>info@behealthy.com</span>
                        </div>
                        <div className="grid grid-cols-[80px_1fr]">
                            <span className="font-medium">Number</span>
                            <span>+94 11 029 4203</span>
                        </div>
                        <div className="grid grid-cols-[80px_1fr]">
                            <span className="font-medium">Fax</span>
                            <span>231241234134132</span>
                        </div>
                    </div>
                </div>
            </div>

            {/* Right side Image */}
            <div className="hidden lg:flex flex-1 relative bg-[#9aa2c8] overflow-hidden items-center justify-center">
                {/* Place your admin login illustration here as /employee_login.png in the public folder */}
                <img
                    src={adminImage}
                    alt="Employee support assistant"
                    className="relative z-10 w-[75%] max-w-[500px] object-contain opacity-90 mix-blend-multiply"
                />
                <div className="absolute right-8 bottom-8 text-indigo-900/60 font-medium text-xl">
                    behealthy
                </div>
            </div>
        </div>
    );
};

export default AdminLogin;
