import {
  pgTable,
  serial,
  text,
  integer,
  timestamp,
  varchar,
} from "drizzle-orm/pg-core";

export const auditResults = pgTable("audit_results", {
  id: serial("id").primaryKey(),
  url: text("url").notNull(),
  status: integer("status").notNull(),
  responseTime: integer("response_time").notNull(),
  title: text("title"),
  metaDescription: text("meta_description"),
  h1Count: integer("h1_count").notNull().default(0),
  missingAltImages: integer("missing_alt_images").notNull().default(0),
  wordCount: integer("word_count").notNull().default(0),
  createdAt: timestamp("created_at").notNull().defaultNow(),
  errorMessage: varchar("error_message", { length: 500 }),
});

export type AuditResult = typeof auditResults.$inferSelect;
export type NewAuditResult = typeof auditResults.$inferInsert;
