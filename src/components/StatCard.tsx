import type { ReactNode } from "react";

interface StatCardProps {
  icon: ReactNode;
  label: string;
  value: string | number;
  status?: "success" | "warning" | "danger" | "neutral";
  subtext?: string;
  delay?: number;
}

export default function StatCard({ icon, label, value, status = "neutral", subtext, delay = 0 }: StatCardProps) {
  const statusColors = {
    success: "border-emerald-500/30 bg-emerald-500/5",
    warning: "border-amber-500/30 bg-amber-500/5",
    danger: "border-red-500/30 bg-red-500/5",
    neutral: "border-slate-700/50 bg-slate-800/30",
  };

  const iconColors = {
    success: "from-emerald-500 to-emerald-600",
    warning: "from-amber-500 to-orange-600",
    danger: "from-red-500 to-red-600",
    neutral: "from-indigo-500 to-purple-600",
  };

  const textColors = {
    success: "text-emerald-400",
    warning: "text-amber-400",
    danger: "text-red-400",
    neutral: "text-white",
  };

  return (
    <div 
      className={`stat-card rounded-xl p-5 border ${statusColors[status]} animate-slide-up`}
      style={{ animationDelay: `${delay}ms` }}
    >
      <div className="flex items-start gap-4">
        <div className={`flex-shrink-0 w-12 h-12 rounded-xl bg-gradient-to-br ${iconColors[status]} flex items-center justify-center shadow-lg`}>
          {icon}
        </div>
        <div className="min-w-0 flex-1">
          <p className="text-sm font-medium text-slate-400 truncate mb-1">
            {label}
          </p>
          <p className={`text-2xl font-bold ${textColors[status]} truncate`}>
            {value}
          </p>
          {subtext && (
            <p className="text-xs text-slate-500 mt-1 truncate">
              {subtext}
            </p>
          )}
        </div>
      </div>
    </div>
  );
}
