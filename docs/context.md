# 🏢 Project: School Peak A school management system

## 1. Core Identity & Vision

**School Peak** is a school management system. The website is multi tenancy system

## 2. The "Future-Proof" Tech Stack

> Using bleeding-edge versions to demonstrate technical leadership.

### **Backend (The Engine)**

* **Java 25 / Spring Boot 4.x:** Focused on high performance and modern language features.
* **Persistence:** SQL/JPA with Flyway for seamless migrations.
* **Database:**  PostgreSQL.
* **Security:** Pure JWT, **Passwordless (OTP via Email/SMS)**. No legacy password management.
* **API:** Fully documented via Swagger/OpenAPI.

### **Frontend (The Experience)**

* **Next.js 16 (App Router).**
* **UI:** Shadcn UI + Tailwind CSS.
* **Consistency:** Custom components library to ensure the "School Peak" look & feel across all pages.
* **Motion:** Professional animations using Framer Motion to reflect a "High-Tech" vibe.

---

## 3. Strategic Website Architecture

### **SEO & AI Discovery (Top Priority)**

Since this is a corporate site, it must be "found" easily:

* **SSR/SSG:** All public-facing pages (Services, Products, Blog) must be Server-Side Rendered.
* **Metadata:** Dynamic metadata for every service/product page.
* **AI-Ready:** Use semantic HTML5 and **JSON-LD Schema** (Organization, SoftwareApplication, Service) so AI search engines (Gemini, Perplexity) can crawl and recommend Tech Peak accurately.

### **Conversion & UX**

* **Internationalization (i18n):** Arabic as the primary identity (RTL), English for global reach.
* **Performance:** Perfect Core Web Vitals (LCP, FID, CLS).
* **Theming:** Elegant Dark/Light mode transition based on brand colors.
* **Trust Signals:** Clean design, fast loading, and professional documentation/case studies.

---

## 4. Development & Clean Code Standards

* **Architecture:** Monolith with a **Clean Layered Approach** (Controller -> Service & impl -> Repo).
* **Principle:** SOLID, DRY, KISS.
* **Refactoring:** Always prioritize reusing existing logic/components to maintain a single source of truth.
* **Security:** Tokens and session data are strictly stored in **HttpOnly & Secure Cookies**.
* **Testing:** Mandatory Unit tests for business logic (Services) and Integration tests for API endpoints.

---

## 5. Specific Instructions for AI Tools

* **Context Awareness:** When adding a new service or feature, always check the `Shared Components` or `Base Services` first.
* **UI/UX:** Always follow the color palette derived from the Tech Peak logo. Use a "Modern Enterprise" aesthetic.
* **Documentation:** Generate Javadoc for Backend and maintain a README for Frontend components.

---

## 6. Others

* Keep code consist
* **API Base Path**: `/api/v1/`
* **Consistency**: Keep all new code and modifications consistent with the existing design, patterns, and conventions found in the codebase.
* **Simplisity**: Keep the code simple and easy to understand.
* Apply best UI/Ux to make our product easy to use , More value, beautiful look.
* Use schema per tenant 
## 📝 Coding Standards

- Follow Java best practices.
- Write self-documenting code.
- Implement comprehensive unit and integration tests.
- Use dependency injection.
- Minimize code complexity.
- Write clean, maintainable code, meaningful variable names, and concise comments explaining complex logic.
- Use Lombok , Docker / Docker compose 