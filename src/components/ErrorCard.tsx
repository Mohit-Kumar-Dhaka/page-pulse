import type { ErrorResponse } from "@/lib/types";

interface ErrorCardProps {
  error: ErrorResponse;
}

function getErrorConfig(status: number) {
  if (status === 400) {
    return {
      bgColor: "bg-amber-500/10",
      borderColor: "border-amber-500/30",
      iconBg: "from-amber-500 to-orange-600",
      textColor: "text-amber-400",
      icon: (
        <svg className="w-7 h-7 text-white" fill="currentColor" viewBox="0 0 20 20">
          <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
        </svg>
      ),
    };
  }
  if (status === 408) {
    return {
      bgColor: "bg-orange-500/10",
      borderColor: "border-orange-500/30",
      iconBg: "from-orange-500 to-red-600",
      textColor: "text-orange-400",
      icon: (
        <svg className="w-7 h-7 text-white" fill="currentColor" viewBox="0 0 20 20">
          <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-12a1 1 0 10-2 0v4a1 1 0 00.293.707l2.828 2.829a1 1 0 101.415-1.415L11 9.586V6z" clipRule="evenodd" />
        </svg>
      ),
    };
  }
  return {
    bgColor: "bg-red-500/10",
    borderColor: "border-red-500/30",
    iconBg: "from-red-500 to-red-700",
    textColor: "text-red-400",
    icon: (
      <svg className="w-7 h-7 text-white" fill="currentColor" viewBox="0 0 20 20">
        <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
      </svg>
    ),
  };
}

export default function ErrorCard({ error }: ErrorCardProps) {
  const config = getErrorConfig(error.status);

  return (
    <div className={`rounded-2xl border-2 ${config.bgColor} ${config.borderColor} p-6 animate-slide-up glow-danger`}>
      <div className="flex items-start gap-5">
        <div className={`flex-shrink-0 w-14 h-14 rounded-2xl bg-gradient-to-br ${config.iconBg} flex items-center justify-center shadow-lg`}>
          {config.icon}
        </div>
        <div className="flex-1 min-w-0">
          <h3 className={`text-xl font-bold ${config.textColor}`}>
            {error.error}
          </h3>
          <p className="mt-2 text-slate-400">
            {error.message}
          </p>
          {error.status > 0 && (
            <div className="mt-4 flex items-center gap-3">
              <span className={`px-3 py-1 rounded-full text-xs font-medium ${config.bgColor} ${config.textColor} border ${config.borderColor}`}>
                Status: {error.status}
              </span>
              <span className="text-xs text-slate-500">
                {new Date(error.timestamp).toLocaleTimeString()}
              </span>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
