import React, { useState } from 'react';
import { ExternalLink } from 'lucide-react';

interface DialogWrapperProps {
  open: boolean;
  title: string;
  onClose: () => void;
  children: React.ReactNode;
  actions?: React.ReactNode;
}

const DialogWrapper: React.FC<DialogWrapperProps> = ({
  open,
  title,
  onClose,
  children,
  actions,
}) => {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 p-4"
      role="dialog"
      aria-modal="true"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded bg-white dark:bg-[#2b2b2b] text-neutral-900 dark:text-neutral-100 shadow-2xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-6 pt-5 pb-2">
          <h2 className="text-lg font-medium">{title}</h2>
        </div>
        <div className="px-6 py-2 text-sm text-neutral-700 dark:text-neutral-300 leading-relaxed">
          {children}
        </div>
        <div className="px-4 py-3 flex flex-wrap items-center justify-end gap-1">
          {actions}
        </div>
      </div>
    </div>
  );
};

export const FirstLaunchDialog: React.FC<{
  open: boolean;
  onClose: () => void;
}> = ({ open, onClose }) => (
  <DialogWrapper
    open={open}
    title="CPUSpeed"
    onClose={onClose}
    actions={
      <button
        type="button"
        onClick={onClose}
        className="px-4 py-2 text-sm font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 rounded transition-colors cursor-pointer"
      >
        Close
      </button>
    }
  >
    <div className="space-y-3">
      <p>Thank you for downloading this app.</p>
      <p>
        Please note that if you underclock your device, it might freeze or even
        shutdown in the worst case. If you overclock your device, it might
        become warm and battery may run out quickly.
      </p>
      <p>
        This app might not work on your device. In this case, you may try other
        apps.
      </p>
    </div>
  </DialogWrapper>
);

export const WhatsNewDialog: React.FC<{
  open: boolean;
  onClose: () => void;
}> = ({ open, onClose }) => (
  <DialogWrapper
    open={open}
    title="Version 1.0.9"
    onClose={onClose}
    actions={
      <button
        type="button"
        onClick={onClose}
        className="px-4 py-2 text-sm font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 rounded transition-colors cursor-pointer"
      >
        Close
      </button>
    }
  >
    <div className="space-y-2">
      <p className="font-medium text-neutral-900 dark:text-neutral-100">
        Thank you for 50k downloads :)
      </p>
      <ul className="space-y-1 text-neutral-700 dark:text-neutral-300">
        <li>- Added dark theme support</li>
        <li>- Minor UI improvements</li>
        <li>- Updated privacy policy</li>
      </ul>
    </div>
  </DialogWrapper>
);

export const AboutDialog: React.FC<{
  open: boolean;
  onClose: () => void;
  onOpenLicenses: () => void;
}> = ({ open, onClose, onOpenLicenses }) => (
  <DialogWrapper
    open={open}
    title=""
    onClose={onClose}
    actions={
      <>
        <a
          href="https://github.com/HenryQuan/CPUSpeed"
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex items-center gap-1 px-3 py-2 text-xs font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 rounded transition-colors"
        >
          GITHUB <ExternalLink className="w-3.5 h-3.5" />
        </a>
        <a
          href="https://github.com/HenryQuan/CPUSpeed/blob/master/Privacy%20Policy.md"
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex items-center gap-1 px-3 py-2 text-xs font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 rounded transition-colors"
        >
          PRIVACY POLICY <ExternalLink className="w-3.5 h-3.5" />
        </a>
        <button
          type="button"
          onClick={onOpenLicenses}
          className="px-3 py-2 text-xs font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 rounded transition-colors cursor-pointer"
        >
          LICENSES
        </button>
        <button
          type="button"
          onClick={onClose}
          className="px-3 py-2 text-xs font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 rounded transition-colors cursor-pointer"
        >
          Close
        </button>
      </>
    }
  >
    <div className="flex items-center gap-4 mb-4">
      <img
        src="./ic_launcher.png"
        alt="CPUSpeed icon"
        className="w-12 h-12 rounded-lg shadow-sm"
      />
      <div>
        <h3 className="text-xl font-medium text-neutral-900 dark:text-neutral-100">
          CPUSpeed
        </h3>
        <p className="text-sm text-neutral-500 dark:text-neutral-400">1.0.9</p>
      </div>
    </div>
    <p>
      It aims to help you set CPUSpeed easily for rooted android devices. Please
      visit my Github repository for more info.
    </p>
  </DialogWrapper>
);

export const LicensesDialog: React.FC<{
  open: boolean;
  onClose: () => void;
}> = ({ open, onClose }) => (
  <DialogWrapper
    open={open}
    title="Open Source Licenses"
    onClose={onClose}
    actions={
      <button
        type="button"
        onClick={onClose}
        className="px-4 py-2 text-sm font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 rounded transition-colors cursor-pointer"
      >
        Close
      </button>
    }
  >
    <div className="space-y-2 max-h-60 overflow-y-auto pr-1 text-xs">
      <div className="p-2.5 rounded bg-neutral-100 dark:bg-neutral-800">
        <div className="font-semibold">CPUSpeed (HenryQuan/CPUSpeed)</div>
        <div className="text-neutral-500 dark:text-neutral-400">
          Original Android/Flutter application adapted for web runtime.
        </div>
      </div>
      <div className="p-2.5 rounded bg-neutral-100 dark:bg-neutral-800">
        <div className="font-semibold">React &amp; ReactDOM</div>
        <div className="text-neutral-500 dark:text-neutral-400">MIT License</div>
      </div>
      <div className="p-2.5 rounded bg-neutral-100 dark:bg-neutral-800">
        <div className="font-semibold">Lucide Icons &amp; Tailwind CSS</div>
        <div className="text-neutral-500 dark:text-neutral-400">
          ISC / MIT License
        </div>
      </div>
    </div>
  </DialogWrapper>
);

export const FeedbackDialog: React.FC<{
  open: boolean;
  onClose: () => void;
  onSubmit: (message: string) => void;
}> = ({ open, onClose, onSubmit }) => {
  const [text, setText] = useState('');

  const handleSend = () => {
    if (!text.trim()) return;
    onSubmit(text.trim());
    setText('');
    onClose();
  };

  return (
    <DialogWrapper
      open={open}
      title="Send Feedback"
      onClose={onClose}
      actions={
        <>
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 text-sm font-medium uppercase tracking-wide text-neutral-600 dark:text-neutral-300 hover:bg-neutral-500/10 rounded transition-colors cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={handleSend}
            disabled={!text.trim()}
            className="px-4 py-2 text-sm font-medium uppercase tracking-wide text-[#008577] dark:text-[#03dac6] hover:bg-[#008577]/10 disabled:opacity-40 rounded transition-colors cursor-pointer"
          >
            Send
          </button>
        </>
      }
    >
      <p className="mb-3">
        Share feedback or report device compatibility issues for CPUSpeed 1.0.9.
      </p>
      <textarea
        rows={4}
        value={text}
        onChange={(e) => setText(e.target.value)}
        placeholder="Describe your device model, kernel, or issue..."
        className="w-full rounded border border-neutral-300 dark:border-neutral-600 bg-transparent px-3 py-2 text-sm focus:outline-none focus:border-[#008577] dark:focus:border-[#03dac6]"
      />
    </DialogWrapper>
  );
};
