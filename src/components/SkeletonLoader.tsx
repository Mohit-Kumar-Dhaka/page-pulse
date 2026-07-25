export default function SkeletonLoader() {
  return (
    <div className="space-y-6 animate-slide-up">
      {/* Header skeleton */}
      <div className="card-glass rounded-2xl p-6 border border-slate-700/50">
        <div className="flex items-center gap-4">
          <div className="w-14 h-14 rounded-2xl animate-shimmer" />
          <div className="flex-1 space-y-3">
            <div className="h-5 w-40 rounded-lg animate-shimmer" />
            <div className="h-3 w-64 rounded-lg animate-shimmer" />
          </div>
        </div>
      </div>

      {/* Stats grid skeleton */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {Array.from({ length: 6 }).map((_, i) => (
          <div key={i} className="rounded-xl p-5 border border-slate-700/30 bg-slate-800/20">
            <div className="flex items-start gap-4">
              <div className="w-12 h-12 rounded-xl animate-shimmer flex-shrink-0" />
              <div className="flex-1 space-y-2">
                <div className="h-3 w-20 rounded animate-shimmer" />
                <div className="h-7 w-16 rounded animate-shimmer" />
                <div className="h-2 w-24 rounded animate-shimmer" />
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Loading text */}
      <div className="flex justify-center">
        <div className="inline-flex items-center gap-4 px-6 py-4 rounded-2xl card-glass border border-indigo-500/30">
          <div className="relative">
            <div className="w-10 h-10 rounded-full border-4 border-indigo-500/30 border-t-indigo-500 animate-spin-slow" />
          </div>
          <div>
            <p className="text-sm font-medium text-white">Analyzing website...</p>
            <p className="text-xs text-slate-500">Fetching and parsing HTML content</p>
          </div>
        </div>
      </div>
    </div>
  );
}
