import { z } from "zod";

export const createTenantSchema = z.object({
  name: z
    .string()
    .min(2, "Name must be at least 2 characters")
    .max(255, "Name must be less than 255 characters"),
  slug: z
    .string()
    .min(2, "Slug must be at least 2 characters")
    .max(50, "Slug must be less than 50 characters")
    .regex(/^[a-z0-9-]+$/, "Slug can only contain lowercase letters, numbers, and hyphens"),
  customDomain: z
    .string()
    .optional()
    .refine(
      (val) => !val || /^[a-zA-Z0-9][a-zA-Z0-9-]{0,61}[a-zA-Z0-9]?(\.[a-zA-Z]{2,})+$/.test(val),
      "Invalid domain format"
    ),
  planType: z.enum(["basic", "standard", "premium"]),
  enabledModules: z.array(z.string()).min(1, "Select at least one module"),
});

export type CreateTenantInput = z.infer<typeof createTenantSchema>;

export const updateTenantSchema = z.object({
  name: z
    .string()
    .min(2, "Name must be at least 2 characters")
    .max(255, "Name must be less than 255 characters")
    .optional(),
  customDomain: z
    .string()
    .optional()
    .refine(
      (val) => !val || /^[a-zA-Z0-9][a-zA-Z0-9-]{0,61}[a-zA-Z0-9]?(\.[a-zA-Z]{2,})+$/.test(val),
      "Invalid domain format"
    ),
  primaryColor: z
    .string()
    .regex(/^#[0-9A-Fa-f]{6}$/, "Invalid color format")
    .optional(),
  secondaryColor: z
    .string()
    .regex(/^#[0-9A-Fa-f]{6}$/, "Invalid color format")
    .optional(),
  enabledModules: z.array(z.string()).min(1, "Select at least one module").optional(),
});

export type UpdateTenantInput = z.infer<typeof updateTenantSchema>;

export const statusChangeSchema = z.object({
  status: z.enum(["active", "suspended", "trial"]),
  reason: z.string().max(500, "Reason must be less than 500 characters").optional(),
});

export type StatusChangeInput = z.infer<typeof statusChangeSchema>;
