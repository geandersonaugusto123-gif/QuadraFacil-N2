import type { SVGProps } from "react";
type Props = SVGProps<SVGSVGElement> & { size?: number };
const paths: Record<string, string> = {
  LayoutDashboard: "M3 3h7v7H3z M14 3h7v11h-7z M3 14h7v7H3z M14 18h7v3h-7z",
  CalendarDays:
    "M4 5h16v16H4z M8 3v4 M16 3v4 M4 10h16 M8 14h1 M15 14h1 M8 18h1 M15 18h1",
  MapPin:
    "M20 10c0 6-8 12-8 12S4 16 4 10a8 8 0 1 1 16 0z M15 10a3 3 0 1 1-6 0 3 3 0 1 1 6 0z",
  Users:
    "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M20 21v-2a4 4 0 0 0-3-4 M16 3a4 4 0 0 1 0 8",
  ShieldCheck: "M12 3l8 3v6c0 5-8 9-8 9s-8-4-8-9V6z M8 12l3 3 5-6",
  Ticket: "M3 7h18v4a2 2 0 0 0 0 4v4H3v-4a2 2 0 0 0 0-4z M15 7v3 M15 14v5",
  Wallet: "M3 6h17v15H3z M3 6V3h14v3 M15 12h6v5h-6z",
  LogOut: "M9 3H4v18h5 M9 12h12 M17 8l4 4-4 4",
  ArrowUpRight: "M6 18L18 6 M6 6h12v12",
  ArrowRight: "M4 12h16 M14 6l6 6-6 6",
  Pencil: "M16 3l5 5-12 12-6 1 1-6z M14 5l5 5",
  Trash2: "M3 6h18 M8 6V3h8v3 M5 6l1 15h12l1-15 M10 10v7 M14 10v7",
  Inbox: "M3 14l4-10h10l4 10v6H3z M3 14h6l1 3h4l1-3h6",
  Save: "M3 3h15l3 3v15H3z M7 3v6h10V3 M7 21v-8h10v8",
  Upload: "M12 16V3 M7 8l5-5 5 5 M3 15v6h18v-6",
  X: "M6 6l12 12 M6 18L18 6",
  Plus: "M12 5v14 M5 12h14",
  Search: "M17 10a7 7 0 1 1-14 0 7 7 0 0 1 14 0 M15 15l6 6",
  RefreshCw:
    "M21 4v6h-6 M3 20v-6h6 M20 10a8 8 0 0 0-14-5L3 8 M4 14a8 8 0 0 0 14 5l3-3",
  AlertCircle: "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0 M12 8v5 M12 17h.01",
  CheckCircle2: "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0 M7 12l3 3 7-7",
};
const icon = (name: string) =>
  function Icon({ size = 24, ...props }: Props) {
    return (
      <svg
        width={size}
        height={size}
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.7"
        strokeLinecap="round"
        strokeLinejoin="round"
        aria-hidden="true"
        {...props}
      >
        <path d={paths[name]} />
      </svg>
    );
  };
export const LayoutDashboard = icon("LayoutDashboard"),
  CalendarDays = icon("CalendarDays"),
  MapPin = icon("MapPin"),
  Users = icon("Users"),
  ShieldCheck = icon("ShieldCheck"),
  Ticket = icon("Ticket"),
  Wallet = icon("Wallet"),
  LogOut = icon("LogOut"),
  ArrowUpRight = icon("ArrowUpRight"),
  ArrowRight = icon("ArrowRight"),
  Pencil = icon("Pencil"),
  Trash2 = icon("Trash2"),
  Inbox = icon("Inbox"),
  Save = icon("Save"),
  Upload = icon("Upload"),
  X = icon("X"),
  Plus = icon("Plus"),
  Search = icon("Search"),
  RefreshCw = icon("RefreshCw"),
  AlertCircle = icon("AlertCircle"),
  CheckCircle2 = icon("CheckCircle2");
