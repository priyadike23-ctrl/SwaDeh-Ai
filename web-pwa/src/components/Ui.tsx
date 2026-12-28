import React, { useState } from 'react';
import { AlertTriangle, ChevronDown, ChevronUp, Phone, ShieldCheck, X } from 'lucide-react';
import { AppLanguage, t } from '../data/types';
import { AppStrings } from '../data/strings';

export const Card: React.FC<{
  children: React.ReactNode;
  className?: string;
  tone?: 'default' | 'mint' | 'amber' | 'red' | 'blue';
}> = ({ children, className = '', tone = 'default' }) => {
  const toneCls =
    tone === 'mint'
      ? 'bg-mint-container/70 dark:bg-[#0E4530]/60 border-mint-brand/30 text-mint-onContainer dark:text-[#D2F9E8]'
      : tone === 'amber'
      ? 'bg-amber-container/70 dark:bg-[#4A2B04]/50 border-amber-brand/30 text-amber-onContainer dark:text-[#FFE3B0]'
      : tone === 'red'
      ? 'bg-emergency-container/80 dark:bg-[#521010]/60 border-emergency-brand/40 text-emergency-onContainer dark:text-[#FFD6D6]'
      : tone === 'blue'
      ? 'bg-brand-container/60 dark:bg-[#143568]/60 border-brand/25 text-brand-onContainer dark:text-[#DCEAFF]'
      : 'bg-clinical-surface dark:bg-[#111E30] border-clinical-outlineVariant dark:border-[#223550] text-clinical-ink dark:text-[#ECF3FC]';

  return (
    <div className={`rounded-2xl border p-4 shadow-sm ${toneCls} ${className}`}>
      {children}
    </div>
  );
};

export const DisclaimerBanner: React.FC<{ lang: AppLanguage }> = ({ lang }) => (
  <div className="flex items-start gap-2.5 rounded-2xl border border-clinical-outlineVariant bg-clinical-variant/70 px-3 py-2.5 text-xs leading-relaxed text-clinical-secondary dark:border-[#223550] dark:bg-[#1A2A42]/60 dark:text-[#A8BDD8]">
    <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-mint-brand" />
    <span>{t(AppStrings.disclaimer, lang)}</span>
  </div>
);

export const EmergencyBanner: React.FC<{
  lang: AppLanguage;
  signals?: string[];
  isCrisis?: boolean;
  onDismiss?: () => void;
}> = ({ lang, signals = [], isCrisis = false, onDismiss }) => (
  <div
    role="alert"
    className="rounded-2xl border-2 border-emergency-brand bg-emergency-container p-4 text-emergency-onContainer dark:bg-[#4E1111] dark:text-[#FFE0E0]"
  >
    <div className="flex items-start justify-between gap-2">
      <div className="flex items-center gap-2">
        <AlertTriangle className="h-5 w-5 shrink-0 text-emergency-brand" />
        <h3 className="text-sm font-bold">
          {isCrisis
            ? lang === 'HI'
              ? 'तुरंत मदद उपलब्ध है — आप अकेले नहीं हैं'
              : lang === 'MR'
              ? 'तात्काळ मदत उपलब्ध आहे — तुम्ही एकटे नाही'
              : 'Immediate Support Available'
            : lang === 'HI'
            ? 'आपातकालीन संकेत — तुरंत मदद लें'
            : lang === 'MR'
            ? 'आणीबाणीचे संकेत — तात्काळ मदत घ्या'
            : 'Urgent Safety Alert'}
        </h3>
      </div>
      {onDismiss && (
        <button
          onClick={onDismiss}
          aria-label="Dismiss alert"
          className="touch-target flex items-center justify-center rounded-full p-1 hover:bg-black/5"
        >
          <X className="h-4 w-4" />
        </button>
      )}
    </div>
    {signals.length > 0 && (
      <p className="mt-1.5 text-xs font-medium opacity-90">{signals.join(' • ')}</p>
    )}
    <div className="mt-3 flex flex-wrap gap-2">
      {isCrisis ? (
        <a
          href="tel:14416"
          className="touch-target inline-flex flex-1 items-center justify-center gap-2 rounded-xl bg-emergency-brand px-4 py-2.5 text-sm font-bold text-white"
        >
          <Phone className="h-4 w-4" /> Tele-MANAS 14416
        </a>
      ) : (
        <a
          href="tel:108"
          className="touch-target inline-flex flex-1 items-center justify-center gap-2 rounded-xl bg-emergency-brand px-4 py-2.5 text-sm font-bold text-white"
        >
          <Phone className="h-4 w-4" /> 108 Ambulance
        </a>
      )}
      <a
        href="tel:112"
        className="touch-target inline-flex flex-1 items-center justify-center gap-2 rounded-xl bg-white px-4 py-2.5 text-sm font-bold text-emergency-brand border border-emergency-brand/40"
      >
        <Phone className="h-4 w-4" /> Call 112
      </a>
    </div>
  </div>
);

export const Accordion: React.FC<{
  title: string;
  defaultOpen?: boolean;
  children: React.ReactNode;
}> = ({ title, defaultOpen = false, children }) => {
  const [open, setOpen] = useState(defaultOpen);
  return (
    <div className="overflow-hidden rounded-2xl border border-clinical-outlineVariant bg-clinical-variant/40 dark:border-[#223550] dark:bg-[#1A2A42]/40">
      <button
        type="button"
        onClick={() => setOpen((o) => !o)}
        className="touch-target flex w-full items-center justify-between gap-2 px-3.5 py-2.5 text-left text-sm font-semibold"
      >
        <span>{title}</span>
        {open ? <ChevronUp className="h-4 w-4 shrink-0" /> : <ChevronDown className="h-4 w-4 shrink-0" />}
      </button>
      {open && <div className="border-t border-clinical-outlineVariant px-3.5 py-3 text-sm dark:border-[#223550]">{children}</div>}
    </div>
  );
};

export const BottomSheet: React.FC<{
  open: boolean;
  title: string;
  onClose: () => void;
  children: React.ReactNode;
}> = ({ open, title, onClose, children }) => {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-50 flex items-end justify-center bg-black/45 p-0 sm:items-center sm:p-4">
      <div
        className="w-full max-w-[440px] max-h-[88dvh] overflow-y-auto rounded-t-3xl sm:rounded-3xl bg-clinical-surface p-5 shadow-2xl safe-pb dark:bg-[#111E30]"
        role="dialog"
        aria-modal="true"
        aria-label={title}
      >
        <div className="mb-3 flex items-center justify-between gap-2 border-b border-clinical-outlineVariant pb-3 dark:border-[#223550]">
          <h3 className="text-base font-bold">{title}</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="touch-target flex items-center justify-center rounded-full bg-clinical-variant dark:bg-[#1A2A42]"
          >
            <X className="h-4 w-4" />
          </button>
        </div>
        {children}
      </div>
    </div>
  );
};

export const PrimaryBtn: React.FC<React.ButtonHTMLAttributes<HTMLButtonElement>> = ({
  className = '',
  ...props
}) => (
  <button
    {...props}
    className={`touch-target inline-flex items-center justify-center gap-2 rounded-2xl bg-brand px-4 py-3 text-sm font-semibold text-white shadow-sm transition active:scale-[0.98] disabled:opacity-50 ${className}`}
  />
);

export const SecondaryBtn: React.FC<React.ButtonHTMLAttributes<HTMLButtonElement>> = ({
  className = '',
  ...props
}) => (
  <button
    {...props}
    className={`touch-target inline-flex items-center justify-center gap-2 rounded-2xl border border-clinical-outline bg-clinical-surface px-4 py-3 text-sm font-semibold text-clinical-ink transition active:scale-[0.98] disabled:opacity-50 dark:border-[#2D4363] dark:bg-[#1A2A42] dark:text-[#ECF3FC] ${className}`}
  />
);

export const FieldLabel: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <label className="mb-1 block text-xs font-semibold text-clinical-secondary dark:text-[#A8BDD8]">
    {children}
  </label>
);

export const inputCls =
  'min-h-[44px] w-full rounded-xl border border-clinical-outline bg-clinical-surface px-3.5 py-2.5 text-sm text-clinical-ink placeholder:text-clinical-muted focus:border-brand focus:outline-none focus:ring-2 focus:ring-brand/20 dark:border-[#2D4363] dark:bg-[#0D192B] dark:text-[#ECF3FC]';
