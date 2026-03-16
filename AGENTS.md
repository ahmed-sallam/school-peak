# AGENTS.md - Coding Agent Guidelines

## Project Overview

**School Peak** is a multi-tenancy school management system with:
- **Backend**: Java 21 / Spring Boot 4.0.3 (Maven) - `sp/` directory
- **Frontend**: Next.js 16 (App Router) / React 19 / TypeScript / Tailwind CSS 4 - `sp_nextjs/` directory

---

## Build/Lint/Test Commands

### Backend (Spring Boot - sp/)

```bash
# Runfrom sp/ directory
cd sp

# Build project
mvn clean install

# Run application
mvn spring-boot:run

# Run all tests
mvn test

# Run single test class
mvn test -Dtest=ClassName
mvn test -Dtest=ClassName#methodName

# Run with verbose output
mvn test -Dtest=ClassName -X

# Compile only (no tests)
mvn compile

# Package without running tests
mvn package -DskipTests
```

### Frontend (Next.js - sp_nextjs/)

```bash
# Run from sp_nextjs/ directory
cd sp_nextjs

# Install dependencies
npm install

# Development server
npm run dev

# Build for production
npm run build

# Start production server
npm run start

# Run linting
npm run lint

# Type check (add to package.json if needed)
npx tsc --noEmit
```

> **Note**: No test framework is currently configured. Add Jest/Vitest for testing:
> ```bash
> npm install -D vitest @testing-library/react @testing-library/jest-dom
> ```

---

## Code Style Guidelines

### General Principles

- **SOLID, DRY, KISS**: Follow these principles throughout
- **Clean Layered Architecture**: Controller -> Service (interface + impl) -> Repository
- **Self-documenting code**: Meaningful names, minimal comments for complex logic only
- **Single source of truth**: Reuse existing components/services before creating new ones

### Backend (Java/Spring Boot)

#### Package Structure
```
com.tech_peak.sp
├── controller/
├── service/
│ ├── SomeService.java (interface)
│ └── impl/SomeServiceImpl.java
├── repository/
├── model/entity/
├── dto/
├── config/
└── exception/
```

#### Naming Conventions
- **Classes**: PascalCase: `UserService`, `UserServiceImpl`
- **Methods**: camelCase: `findUserById()`
- **Constants**: SCREAMING_SNAKE_CASE: `MAX_RETRIES`
- **Packages**: lowercase: `com.tech_peak.sp.controller`

#### CodeStyle
- Use Lombok annotations: `@Data`, `@Builder`, `@AllArgsConstructor`, `@NoArgsConstructor`
- Use dependency injection via constructor injection (preferred over field injection)
- Use `final` for immutable fields and constants
- Use Java records for DTOs when appropriate: `public record UserDto(Long id, String name) {}`
- API base path: `/api/v1/`

#### Error Handling
- Use `@ControllerAdvice` for global exception handling
- Create custom exceptions extending `RuntimeException`
- Return consistent error response format

#### Testing
- Use JUnit 5 + Spring Boot Test
- Use `@SpringBootTest` for integration tests
- Use `@ExtendWith(MockitoExtension.class)` for unit tests
- Test service layer business logic thoroughly

### Frontend (Next.js/TypeScript)

#### Directory Structure
```
sp_nextjs/
├── app/                    # App Router pages
│   ├── (routes)/          # Route groups
│   ├── layout.tsx
│   └── page.tsx
├── components/
│   ├── ui/                 # Shadcn UI components
│   └── shared/             # Shared custom components
├── lib/                    # Utility functions
├── hooks/                  # Custom React hooks
├── types/                  # TypeScript type definitions
└── services/               # API service functions
```

#### Import Order
```typescript
// 1. React/Next.js imports
import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";

// 2. Third-party libraries
import { motion } from "framer-motion";

// 3. Internal components (use @ alias)
import { Button } from "@/components/ui/button";
import { Header } from "@/components/shared/header";

// 4. Types
import type { User } from "@/types/user";

// 5. Utilities and hooks
import { useAuth } from "@/hooks/useAuth";
import { formatDate } from "@/lib/utils";
```

#### Naming Conventions
- **Components**: PascalCase: `UserProfile.tsx`, `Button.tsx`
- **Hooks**: camelCase with `use` prefix: `useAuth.ts`, `useUserProfile.ts`
- **Utilities**: camelCase: `formatDate.ts`, `apiClient.ts`
- **Types**: PascalCase: `User.ts`, `ApiResponse.ts`
- **Files**: Match export name: `UserProfile.tsx` exports `UserProfile`

#### TypeScript Guidelines
- Use strict mode (enabled in tsconfig.json)
- Prefer interfaces for object types: `interface User { id: string; name: string; }`
- Use type for unions/primitives: `type Status = "active" | "inactive"`
- Use `type` for React component props: `type ButtonProps = { variant?: "primary" | "secondary" };`
- Avoid `any`; use `unknown` when type is truly unknown
- Use const assertions for static data: `const ROLES = ["admin", "user"] as const`

#### React Best Practices
- Use function components with arrow functions: `export const Component = () => {}`
- Use named exports over default exports
- Extract reusable logic into custom hooks
- Keep components small and focused (< 150 lines)
- Use semantic HTML5 elements
- Implement dark/light mode theming with Tailwind's `dark:` prefix

#### Styling (Tailwind CSS 4)
- Use Tailwind utility classes; avoid custom CSS unless necessary
- Use CSS variables for theming: `--background`, `--foreground`
- Mobile-first responsive design: `sm:`, `md:`, `lg:`, `xl:` prefixes
- Group related classes logically: layout -> spacing -> sizing -> typography -> colors

---

## Testing

### Running Tests
- **Backend**: `mvn test` or `mvn test -Dtest=ClassName`
- **Frontend**: Configure Vitest/Jest (not yet set up)

### Test Requirements
- Mandatory unit tests for business logic (Service layer)
- Integration tests for API endpoints
- Test edge cases and error conditions

---

## Security Guidelines

- Tokens/session data stored in **HttpOnly & Secure Cookies** only
- Never log or expose secrets/API keys
- Use environment variables for sensitive configuration
- Validate all user inputs on both frontend and backend
- Use parameterized queries to prevent SQL injection

---

## i18n (Internationalization)

- Arabic (RTL) is primary language
- English for global reach
- Use next-intl or similar for translations
- Keep translation keys organized by feature

---

## Key Reminders for AI Agents

1. **Check existing components/services first** before creating new ones
2. **Follow the established patterns** in the codebase
3. **Use path alias `@/`** for frontend imports
4. **Use constructor injection** in Spring beans
5. **Run lint/typecheck** after making changes: `npm run lint && npx tsc --noEmit`
6. **Run tests** after backend changes: `mvn test`
7. **Keep SSR/SSG** for public-facing pages (SEO requirement)
8. **Apply "Modern Enterprise" aesthetic** with brand colors
9. **API versioning**: Prefix all API routes with `/api/v1/`
10. **Write clean, maintainable code** with meaningful variable names


* Use schema per tenant 