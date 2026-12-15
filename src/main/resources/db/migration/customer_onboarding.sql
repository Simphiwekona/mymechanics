-- Reference migration: inspect your existing schema and assign the next Flyway version before applying.
CREATE TABLE customer_profiles (
    id uuid PRIMARY KEY,
    keycloak_user_id varchar(255) NOT NULL UNIQUE,
    phone_number varchar(16),
    alternative_phone varchar(16),
    onboarding_completed_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT current_timestamp,
    updated_at timestamptz NOT NULL DEFAULT current_timestamp
);
CREATE TABLE customer_addresses (
    id uuid PRIMARY KEY,
    customer_id uuid NOT NULL REFERENCES customer_profiles(id),
    street_address varchar(200) NOT NULL,
    address_line_2 varchar(100),
    suburb varchar(100) NOT NULL,
    city varchar(100) NOT NULL,
    province varchar(40) NOT NULL,
    postal_code varchar(4) NOT NULL CHECK (postal_code ~ '^[0-9]{4}$'),
    is_default boolean NOT NULL DEFAULT false
);
CREATE INDEX ix_customer_addresses_customer ON customer_addresses(customer_id);
CREATE UNIQUE INDEX uq_customer_default_address ON customer_addresses(customer_id) WHERE is_default;
CREATE TABLE vehicles (
    id uuid PRIMARY KEY,
    customer_id uuid NOT NULL REFERENCES customer_profiles(id),
    manufacturer varchar(80) NOT NULL,
    model varchar(80) NOT NULL,
    manufacturing_year integer NOT NULL CHECK (manufacturing_year >= 1900),
    registration_number varchar(16) NOT NULL,
    fuel_type varchar(20) NOT NULL,
    transmission varchar(20) NOT NULL,
    mileage integer CHECK (mileage >= 0),
    vin varchar(17),
    CONSTRAINT uq_customer_vehicle_registration UNIQUE (customer_id, registration_number)
);
