import type { ReactNode } from "react";
import { useAuth } from "../context/AuthContext";

type Props = {
  children: ReactNode;
  currentPage: string;
  onNavigate: (page: string) => void;
};

const navItems = [
  { id: "dashboard", label: "Dashboard" },
  { id: "projects", label: "Projects" },
  { id: "workers", label: "Workers" },
  { id: "attendance", label: "Attendance" },
  { id: "labour-types", label: "Labour Types" },
  { id: "payments", label: "Payments" },
];

const AdminLayout = ({ children, currentPage, onNavigate }: Props) => {
  const { logout } = useAuth();

  return (
    <div className="min-h-screen bg-slate-950 text-slate-50 flex">
      <aside className="w-64 bg-slate-900 border-r border-slate-800 hidden md:flex flex-col">
        <div className="px-6 py-5 border-b border-slate-800">
          <div className="text-xl font-semibold tracking-tight">
            Labour Admin
          </div>
          <p className="text-xs text-slate-400 mt-1">
            Projects • Workers • Payroll
          </p>
        </div>
        <nav className="flex-1 px-3 py-4 space-y-1">
          {navItems.map((item) => (
            <button
              key={item.id}
              onClick={() => onNavigate(item.id)}
              className={`w-full text-left px-3 py-2 rounded-lg text-sm font-medium transition ${
                currentPage === item.id
                  ? "bg-sky-500 text-white shadow"
                  : "text-slate-300 hover:bg-slate-800 hover:text-white"
              }`}
            >
              {item.label}
            </button>
          ))}
        </nav>
        <div className="px-4 py-4 border-t border-slate-800">
          <button
            onClick={logout}
            className="w-full text-sm px-3 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-100"
          >
            Logout
          </button>
        </div>
      </aside>

      <div className="flex-1 flex flex-col">
        <header className="h-16 border-b border-slate-800 bg-slate-900/80 backdrop-blur flex items-center justify-between px-4 md:px-6">
          <div className="md:hidden">
            <span className="font-semibold">Labour Admin</span>
          </div>
          <div className="text-sm text-slate-400 hidden md:block">
            {currentPage === "dashboard" && "Overview"}
            {currentPage === "projects" && "Projects"}
            {currentPage === "workers" && "Workers"}
            {currentPage === "attendance" && "Attendance"}
            {currentPage === "labour-types" && "Labour Types"}
            {currentPage === "payments" && "Payments"}
          </div>
        </header>
        <main className="flex-1 p-4 md:p-6 bg-gradient-to-br from-slate-950 via-slate-950 to-slate-900">
          {children}
        </main>
      </div>
    </div>
  );
};

export default AdminLayout;
