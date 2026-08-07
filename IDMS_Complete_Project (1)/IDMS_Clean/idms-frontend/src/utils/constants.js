// constants.js
export const CATEGORY_COLORS = {
  Invoice:     { bg: "bg-blue-100",   text: "text-blue-800",   hex: "#2563EB" },
  Contract:    { bg: "bg-purple-100", text: "text-purple-800", hex: "#7C3AED" },
  Report:      { bg: "bg-green-100",  text: "text-green-800",  hex: "#059669" },
  Certificate: { bg: "bg-amber-100",  text: "text-amber-800",  hex: "#D97706" },
  Other:       { bg: "bg-gray-100",   text: "text-gray-700",   hex: "#6B7280" },
};

export const STATUS_STYLES = {
  PENDING:    { bg: "bg-gray-100",   text: "text-gray-600",  label: "Pending"    },
  PROCESSING: { bg: "bg-amber-100",  text: "text-amber-700", label: "Processing" },
  PROCESSED:  { bg: "bg-green-100",  text: "text-green-700", label: "Processed"  },
  FAILED:     { bg: "bg-red-100",    text: "text-red-700",   label: "Failed"     },
};

export const FILE_ICONS = {
  "application/pdf":  "📄",
  "image/png":        "🖼️",
  "image/jpeg":       "🖼️",
  "image/tiff":       "🖼️",
  "application/vnd.openxmlformats-officedocument.wordprocessingml.document": "📝",
  "application/msword": "📝",
  "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": "📊",
};
