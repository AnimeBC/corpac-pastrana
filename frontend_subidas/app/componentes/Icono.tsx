import type { ReactNode } from "react";

type Props = {
  name: string;
  className?: string;
  "aria-hidden"?: boolean;
};

const trazos: Record<string, ReactNode> = {
  "mail-outline": (
    <>
      <rect x="3" y="5" width="18" height="14" rx="2" />
      <path d="m3 7 9 6 9-6" />
    </>
  ),
  "lock-closed-outline": (
    <>
      <rect x="5" y="11" width="14" height="10" rx="2" />
      <path d="M8 11V7a4 4 0 0 1 8 0v4" />
    </>
  ),
  "eye-outline": (
    <>
      <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12Z" />
      <circle cx="12" cy="12" r="2.5" />
    </>
  ),
  "eye-off-outline": (
    <>
      <path d="m3 3 18 18" />
      <path d="M10.6 6.2A10.8 10.8 0 0 1 12 6c6.5 0 10 6 10 6a17 17 0 0 1-3.1 3.6" />
      <path d="M6.2 6.2A17 17 0 0 0 2 12s3.5 6 10 6a10.8 10.8 0 0 0 4.4-1" />
    </>
  ),
  "log-in-outline": (
    <>
      <path d="m10 17 5-5-5-5" />
      <path d="M15 12H3" />
      <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4" />
    </>
  ),
  "log-out-outline": (
    <>
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
      <path d="m16 17 5-5-5-5" />
      <path d="M21 12H9" />
    </>
  ),
  "sync-outline": (
    <>
      <path d="M20 7h-5V2" />
      <path d="M4 17h5v5" />
      <path d="M5.6 9A7 7 0 0 1 18 6l2 1" />
      <path d="M18.4 15A7 7 0 0 1 6 18l-2-1" />
    </>
  ),
  "alert-circle-outline": (
    <>
      <circle cx="12" cy="12" r="9" />
      <path d="M12 8v5" />
      <path d="M12 16h.01" />
    </>
  ),
  "warning-outline": (
    <>
      <path d="M10.3 3.9 1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0Z" />
      <path d="M12 9v4" />
      <path d="M12 17h.01" />
    </>
  ),
  "cloud-upload-outline": (
    <>
      <path d="M7 18a5 5 0 0 1-.5-9.98A6 6 0 0 1 18 9a4 4 0 0 1 1 7.87" />
      <path d="M12 12v7" />
      <path d="m9 15 3-3 3 3" />
    </>
  ),
  "document-text-outline": (
    <>
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8Z" />
      <path d="M14 2v6h6" />
      <path d="M8 13h8" />
      <path d="M8 17h5" />
    </>
  ),
  "trash-outline": (
    <>
      <path d="M3 6h18" />
      <path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
      <path d="m19 6-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6" />
      <path d="M10 11v6" />
      <path d="M14 11v6" />
    </>
  ),
  "search-outline": (
    <>
      <circle cx="11" cy="11" r="7" />
      <path d="m20 20-4-4" />
    </>
  ),
  "checkmark-circle-outline": (
    <>
      <circle cx="12" cy="12" r="9" />
      <path d="m8 12 2.5 2.5L16 9" />
    </>
  ),
  "shield-checkmark-outline": (
    <>
      <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10Z" />
      <path d="m8.5 12 2.5 2.5L16 9.5" />
    </>
  ),
  "inventory-outline": (
    <>
      <path d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z" />
      <path d="m4.3 7.7 7.7 4.3 7.7-4.3" />
      <path d="M12 12v9" />
    </>
  ),
  "filter-outline": (
    <>
      <path d="M4 5h16l-6 7v6l-4 2v-8L4 5Z" />
    </>
  ),
  "close-outline": (
    <>
      <path d="m6 6 12 12" />
      <path d="M18 6 6 18" />
    </>
  ),
  "refresh-outline": (
    <>
      <path d="M20 7v5h-5" />
      <path d="M4 17v-5h5" />
      <path d="M6.1 9A7 7 0 0 1 18 6l2 2" />
      <path d="M17.9 15A7 7 0 0 1 6 18l-2-2" />
    </>
  ),
  "chevron-down-outline": (
    <>
      <path d="m6 9 6 6 6-6" />
    </>
  ),
  "chevron-up-outline": (
    <>
      <path d="m18 15-6-6-6 6" />
    </>
  ),
  "arrow-back-outline": (
    <>
      <path d="M19 12H5" />
      <path d="m12 19-7-7 7-7" />
    </>
  ),
  "arrow-forward-outline": (
    <>
      <path d="M5 12h14" />
      <path d="m12 5 7 7-7 7" />
    </>
  ),
  "image-outline": (
    <>
      <rect x="3" y="4" width="18" height="16" rx="2" />
      <circle cx="8.5" cy="9.5" r="1.5" />
      <path d="m21 15-5-5L5 20" />
    </>
  ),
  "storefront-outline": (
    <>
      <path d="M4 10v10h16V10" />
      <path d="M3 10 5 4h14l2 6" />
      <path d="M3 10a3 3 0 0 0 6 0 3 3 0 0 0 6 0 3 3 0 0 0 6 0" />
    </>
  ),
  "pricetag-outline": (
    <>
      <path d="M20 13 13 20a2 2 0 0 1-2.8 0L3 12.8V3h9.8L20 10.2a2 2 0 0 1 0 2.8Z" />
      <circle cx="7.5" cy="7.5" r="1.2" />
    </>
  ),
  "people-outline": (
    <>
      <circle cx="9" cy="8" r="3" />
      <path d="M3 20v-1a6 6 0 0 1 12 0v1" />
      <path d="M16 4.5a3 3 0 0 1 0 5.8" />
      <path d="M18 20v-1a5.7 5.7 0 0 0-2.5-4.7" />
    </>
  ),
  "person-add-outline": (
    <>
      <circle cx="9" cy="8" r="3" />
      <path d="M3 20v-1a6 6 0 0 1 12 0v1" />
      <path d="M19 8v6" />
      <path d="M16 11h6" />
    </>
  ),
  "create-outline": (
    <>
      <path d="m4 20 4.4-1.1L19.8 7.5a2.1 2.1 0 0 0-3-3L5.4 15.9 4 20Z" />
      <path d="m15 6 3 3" />
    </>
  ),
  "power-outline": (
    <>
      <path d="M12 3v9" />
      <path d="M7.1 5.4a8 8 0 1 0 9.8 0" />
    </>
  ),
};

export default function Icono({
  name,
  className,
  "aria-hidden": ariaHidden = true,
}: Props) {
  return (
    <svg
      className={`icono ${className || ""}`.trim()}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden={ariaHidden}
      focusable="false"
    >
      {trazos[name] || <circle cx="12" cy="12" r="9" />}
    </svg>
  );
}
