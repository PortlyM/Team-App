import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'

export function middleware(request: NextRequest) {
    const token = request.cookies.get('session_token')?.value
    const refreshToken = request.cookies.get('refresh_token')?.value
    const hasSession = Boolean(token || refreshToken)

    const { pathname } = request.nextUrl
    const isProtectedRoute = pathname.startsWith('/dashboard') || pathname.startsWith('/team')
    const isAuthRoute = pathname === '/login' || pathname === '/register'

    if (isProtectedRoute && !hasSession) {
        return NextResponse.redirect(new URL('/login', request.url))
    }

    if (isAuthRoute && hasSession) {
        return NextResponse.redirect(new URL('/dashboard', request.url))
    }

    return NextResponse.next()
}
