import React from 'react';

interface Props {
  color: 'VERDE' | 'AMARILLO' | 'ROJO';
  diasRestantes: number;
}

export const SemaforoBadge: React.FC<Props> = ({ color, diasRestantes }) => {
  const styles =
    color === 'VERDE'
      ? 'bg-emerald-100 text-emerald-800 border-emerald-300'
      : color === 'AMARILLO'
      ? 'bg-amber-100 text-amber-800 border-amber-300'
      : 'bg-red-100 text-red-800 border-red-300';

  const dot =
    color === 'VERDE'
      ? 'bg-emerald-500'
      : color === 'AMARILLO'
      ? 'bg-amber-500'
      : 'bg-red-600 animate-pulse';

  return (
    <span className={`inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-bold border ${styles}`}>
      <span className={`w-2.5 h-2.5 rounded-full ${dot}`} />
      {color} ({diasRestantes}d)
    </span>
  );
};
