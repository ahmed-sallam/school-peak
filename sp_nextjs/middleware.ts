import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";

const protectedRoutes = ["/super-admin"];
const publicRoutes = ["/login", "/verify-otp", "/"];

export async function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  const isProtectedRoute = protectedRoutes.some((route) =>
    pathname.startsWith(route)
  );
  const isPublicRoute = publicRoutes.some((route) =>
    pathname === route || pathname.startsWith(route)
  );

  const authToken = request.cookies.get("auth_token")?.value;

  if (isProtectedRoute && !authToken) {
    return NextResponse.redirect(new URL("/login", request.url));
  }

  if (isPublicRoute && authToken && pathname !== "/") {
    return NextResponse.redirect(new URL("/super-admin", request.url));
  }

  return NextResponse.next();
}

export const config = {
  matcher: ["/((?!api|_next/static|_next/image|favicon.ico).*)"],
};
