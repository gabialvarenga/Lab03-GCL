import React, { useEffect } from "react";
import { ToastMessage, ToastType } from "../contexts/ToastContext";

interface ToastProps {
  toast: ToastMessage;
  onClose: (id: string) => void;
}

const Toast: React.FC<ToastProps> = ({ toast, onClose }) => {
  useEffect(() => {
    if (toast.duration && toast.duration > 0) {
      const timer = setTimeout(() => {
        onClose(toast.id);
      }, toast.duration);
      return () => clearTimeout(timer);
    }
  }, [toast, onClose]);

  const getIcon = (type: ToastType) => {
    switch (type) {
      case "success":
        return "✓";
      case "error":
        return "✕";
      case "warning":
        return "⚠";
      case "info":
        return "ℹ";
    }
  };

  const getColors = (type: ToastType) => {
    switch (type) {
      case "success":
        return "bg-green-50 border-green-200 text-green-800";
      case "error":
        return "bg-red-50 border-red-200 text-red-800";
      case "warning":
        return "bg-yellow-50 border-yellow-200 text-yellow-800";
      case "info":
        return "bg-blue-50 border-blue-200 text-blue-800";
    }
  };

  const getIconColor = (type: ToastType) => {
    switch (type) {
      case "success":
        return "text-green-600";
      case "error":
        return "text-red-600";
      case "warning":
        return "text-yellow-600";
      case "info":
        return "text-blue-600";
    }
  };

  return (
    <div
      className={`
        ${getColors(toast.type)}
        border rounded-lg shadow-lg p-4 mb-3 flex items-start gap-3
        animate-in slide-in-from-right-full duration-300
        max-w-md
      `}
      role="alert"
      aria-live="polite"
      aria-atomic="true"
    >
      <span
        className={`text-xl font-bold flex-shrink-0 ${getIconColor(
          toast.type
        )}`}
      >
        {getIcon(toast.type)}
      </span>
      <p className="flex-1 text-sm font-medium">{toast.message}</p>
      <button
        onClick={() => onClose(toast.id)}
        className="text-xl leading-none opacity-50 hover:opacity-100 transition-opacity flex-shrink-0"
        aria-label="Fechar notificação"
      >
        ×
      </button>
    </div>
  );
};

export default Toast;
