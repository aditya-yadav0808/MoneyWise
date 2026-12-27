import { useState } from 'react';
import { ShieldAlert, X } from 'lucide-react';
import { DEMO_NOTE } from '../../utils/constants';

export default function DemoBanner() {
  const [hidden, setHidden] = useState(() => sessionStorage.getItem('mm_banner') === '1');
  if (hidden) return null;
  return (
    <div className="flex items-start gap-3 border-b border-amber-200 bg-amber-50 px-4 py-2 text-xs text-amber-900 dark:border-amber-900 dark:bg-amber-950 dark:text-amber-200" role="note">
      <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true" />
      <p className="flex-1">{DEMO_NOTE}</p>
      <button aria-label="Dismiss notice" onClick={() => { sessionStorage.setItem('mm_banner', '1'); setHidden(true); }}><X className="h-4 w-4" /></button>
    </div>
  );
}
