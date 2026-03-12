import { type FormEvent, useState } from "react";
import { sendOtp, verifyOtp } from "../api/authApi";
import { useAuth } from "../context/AuthContext";


const LoginPage = () => {
  const { login } = useAuth();
  const [step, setStep] = useState<"EMAIL" | "OTP">("EMAIL");
  const [email, setEmail] = useState("");
  const [otp, setOtp] = useState("");
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const handleSendOtp = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setMessage(null);
    if (!email.trim()) {
      setError("Email is required");
      return;
    }
    try {
      setLoading(true);
      await sendOtp(email.trim());
      setMessage("OTP sent to your email");
      setStep("OTP");
    } catch (err: any) {
      // Extract error message from various possible error formats
      let errorMessage = "Failed to send OTP";
      if (err?.response?.data) {
        if (typeof err.response.data === "string") {
          errorMessage = err.response.data;
        } else if (err.response.data.message) {
          errorMessage = err.response.data.message;
        } else if (err.response.data.error) {
          errorMessage = err.response.data.error;
        } else if (err.response.status === 503) {
          errorMessage = "Service temporarily unavailable. Please try again in a moment.";
        }
      } else if (err?.message) {
        errorMessage = err.message;
      }
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setMessage(null);
    if (!otp.trim()) {
      setError("OTP is required");
      return;
    }
    try {
      setLoading(true);
      const token = await verifyOtp(email.trim(), otp.trim());
      login(token);
    } catch (err: any) {
      // Extract error message from various possible error formats
      let errorMessage = "Invalid or expired OTP";
      if (err?.response?.data) {
        if (typeof err.response.data === "string") {
          errorMessage = err.response.data;
        } else if (err.response.data.message) {
          errorMessage = err.response.data.message;
        } else if (err.response.data.error) {
          errorMessage = err.response.data.error;
        } else if (err.response.status === 503) {
          errorMessage = "Service temporarily unavailable. Please try again in a moment.";
        }
      } else if (err?.message) {
        errorMessage = err.message;
      }
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex bg-slate-950 text-slate-50">
      <div className="hidden lg:flex lg:w-1/2 bg-gradient-to-br from-sky-500 via-indigo-500 to-slate-900 items-center justify-center">
        <div className="max-w-md px-8">
          <h1 className="text-4xl font-bold mb-4">
            Labour & Payroll Management
          </h1>
          <p className="text-slate-100/80 mb-6">
            Secure OTP login. Manage projects, workers, attendance, and payroll
            from a single dashboard.
          </p>
          <ul className="space-y-2 text-sm text-slate-100/80">
            <li>• Microservices backend (Auth, Labour, Payroll)</li>
            <li>• Weekly project payroll reports</li>
            <li>• Automatic PDF invoice generation</li>
          </ul>
        </div>
      </div>

      <div className="flex-1 flex items-center justify-center px-4 sm:px-6 lg:px-8">
        <div className="w-full max-w-md">
          <div className="bg-slate-900/80 border border-slate-800 rounded-2xl shadow-2xl shadow-slate-900/60 p-8 backdrop-blur">
            <h2 className="text-2xl font-semibold mb-1">
              {step === "EMAIL" ? "Sign in with Email" : "Enter OTP"}
            </h2>
            <p className="text-sm text-slate-400 mb-6">
              {step === "EMAIL"
                ? "Enter your registered email address to receive an OTP."
                : "We have sent a 6-digit code to your email."}
            </p>

            {message && (
              <div className="mb-4 text-xs text-emerald-300 bg-emerald-900/40 border border-emerald-800 px-3 py-2 rounded-lg">
                {message}
              </div>
            )}
            {error && (
              <div className="mb-4 text-xs text-red-300 bg-red-900/40 border border-red-800 px-3 py-2 rounded-lg">
                {error}
              </div>
            )}

            {step === "EMAIL" ? (
              <form onSubmit={handleSendOtp} className="space-y-4">
                <div>
                  <label className="block text-xs font-medium text-slate-400 mb-1">
                    Email
                  </label>
                  <input
                    type="email"
                    className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                    placeholder="you@example.com"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                </div>
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full mt-2 inline-flex justify-center items-center rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium px-4 py-2 disabled:opacity-50"
                >
                  {loading ? "Sending..." : "Send OTP"}
                </button>
              </form>
            ) : (
              <form onSubmit={handleVerifyOtp} className="space-y-4">
                <div>
                  <label className="block text-xs font-medium text-slate-400 mb-1">
                    Email
                  </label>
                  <input
                    type="email"
                    disabled
                    className="w-full rounded-lg bg-slate-950/70 border border-slate-800 px-3 py-2 text-sm text-slate-400"
                    value={email}
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-400 mb-1">
                    OTP
                  </label>
                  <input
                    type="text"
                    maxLength={6}
                    className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm tracking-[0.3em] text-center font-semibold focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                    placeholder="123456"
                    value={otp}
                    onChange={(e) => setOtp(e.target.value)}
                  />
                </div>
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full mt-2 inline-flex justify-center items-center rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium px-4 py-2 disabled:opacity-50"
                >
                  {loading ? "Verifying..." : "Verify OTP & Sign In"}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setStep("EMAIL");
                    setOtp("");
                    setMessage(null);
                    setError(null);
                  }}
                  className="w-full text-xs text-slate-400 hover:text-sky-300 mt-2"
                >
                  Change email
                </button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
