CREATE TABLE service_categories (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    code varchar(64) NOT NULL UNIQUE,
    name varchar(120) NOT NULL,
    description varchar(500) NOT NULL,
    active boolean NOT NULL DEFAULT true,
    display_order integer NOT NULL DEFAULT 0 CHECK (display_order >= 0)
);

CREATE TABLE service_catalogue (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id uuid NOT NULL REFERENCES service_categories(id) ON DELETE RESTRICT,
    code varchar(64) NOT NULL UNIQUE,
    name varchar(120) NOT NULL,
    description varchar(500) NOT NULL,
    pricing_model varchar(32) NOT NULL CHECK (pricing_model IN ('INSPECTION_QUOTE', 'SERVICE_QUOTE')),
    estimated_duration_minutes integer CHECK (estimated_duration_minutes > 0),
    supports_asap boolean NOT NULL DEFAULT false,
    supports_scheduled boolean NOT NULL DEFAULT true,
    active boolean NOT NULL DEFAULT true,
    display_order integer NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    CHECK (NOT active OR supports_asap OR supports_scheduled)
);

CREATE INDEX idx_service_catalogue_category ON service_catalogue(category_id);
