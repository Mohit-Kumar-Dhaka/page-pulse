"use client";

import type { RecentSearch } from "@/lib/types";

interface RecentSearchesProps {
  searches: RecentSearch[];
  onSelect: (url: string) => void;
}

function formatTimeAgo(isoDate: string): string {
  const now = Date.now();
  const then = new Date(isoDate).getTime();
  const diffMs = now - then;
  const diffSec = Math.floor(diffMs / 1000);
  const diffMin = Math.floor(diffSec / 60);
  const diffHour = Math.floor(diffMin / 60);
  const diffDay = Math.floor(diffHour / 24);

  if (diffSec < 60) return "Just now";
  if (diffMin < 60) return `${diffMin}m ago`;
  if (diffHour < 24) return `${diffHour}h ago`;
  return `${diffDay}d ago`;
}

function extractDomain(url: string): string {
  try {
    return new URL(url).hostname;
  } catch {
    return url;
  }
}

export default function RecentSearches({ searches, onSelect }: RecentSearchesProps) {
  return (
    <div className="card-glass rounded-2xl p-6 border border-slate-700/50 animate-slide-up">
      <div className="flex items-center gap-3 mb-5">
        <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-violet-500 to-purple-600 flex items-center justify-center">
          <svg className="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
        </div>
        <div>
          <h3 className="text-lg font-bold text-white">Recent Audits</h3>
          <p className="text-xs text-slate-500">Click to re-audit</p>
        </div>
      </div>

      <div className="space-y-2">
        {searches.map((search, index) => (
          <button
            key={search.id}
            onClick={() => onSelect(search.url)}
            className="w-full flex items-center justify-between gap-3 p-4 rounded-xl bg-slate-800/30 hover:bg-slate-800/60 border border-transparent hover:border-indigo-500/30 transition-all duration-300 group text-left animate-slide-in-right"
            style={{ animationDelay: `${index * 50}ms` }}
          >
            <div className="flex items-center gap-3 min-w-0 flex-1">
              <div className={`w-3 h-3 rounded-full flex-shrink-0 ${
                search.status >= 200 && search.status < 300
                  ? "bg-emerald-400 shadow-lg shadow-emerald-500/30"
                  : search.status >= 300 && search.status < 400
                  ? "bg-amber-400 shadow-lg shadow-amber-500/30"
                  : "bg-red-400 shadow-lg shadow-red-500/30"
              }`} />
              <div className="min-w-0 flex-1">
                <p className="text-sm font-medium text-slate-200 truncate group-hover:text-indigo-400 transition-colors">
                  {extractDomain(search.url)}
                </p>
                {search.title && (
                  <p className="text-xs text-slate-500 truncate mt-0.5">
                    {search.title}
                  </p>
                )}
              </div>
            </div>
            <div className="flex items-center gap-3 flex-shrink-0">
              <span className="px-2 py-1 rounded text-xs font-medium bg-slate-700/50 text-slate-400 hidden sm:inline">
                {search.responseTime}ms
              </span>
              <span className="text-xs text-slate-500">
                {formatTimeAgo(search.createdAt)}
              </span>
              <svg className="w-4 h-4 text-slate-600 group-hover:text-indigo-400 transition-colors" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
              </svg>
            </div>
          </button>
        ))}
      </div>
    </div>
  );
}
