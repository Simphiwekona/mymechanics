-- Run once on mymechanics, NOT on Keycloak. Stop Spring Boot first.
BEGIN;
CREATE TABLE service_bookings (
 id uuid PRIMARY KEY, reference varchar(40) NOT NULL UNIQUE,
 customer_id uuid NOT NULL REFERENCES customer_profiles(id), client_request_id uuid NOT NULL,
 request_hash varchar(64) NOT NULL,
 vehicle_id uuid NOT NULL REFERENCES vehicles(id), service_id uuid NOT NULL REFERENCES service_catalogue(id),
 service_code varchar(64) NOT NULL, service_name varchar(120) NOT NULL, pricing_model varchar(32) NOT NULL,
 vehicle_manufacturer varchar(80) NOT NULL, vehicle_model varchar(80) NOT NULL, vehicle_year integer NOT NULL,
 vehicle_registration varchar(16) NOT NULL,
 booking_type varchar(16) NOT NULL CHECK (booking_type IN ('ASAP','SCHEDULED')),
 delivery_mode varchar(16) NOT NULL CHECK (delivery_mode IN ('MOBILE','WORKSHOP')),
 status varchar(32) NOT NULL CHECK (status IN ('REQUESTED','CANCELLED')),
 scheduled_at timestamptz, description varchar(2000) NOT NULL,
 source_address_id uuid, street_address varchar(200) NOT NULL, address_line_2 varchar(100),
 suburb varchar(100) NOT NULL, city varchar(100) NOT NULL, province varchar(40) NOT NULL,
 postal_code varchar(4) NOT NULL CHECK (postal_code ~ '^[0-9]{4}$'),
 latitude numeric(9,6), longitude numeric(9,6),
 created_at timestamptz NOT NULL, updated_at timestamptz NOT NULL, version bigint NOT NULL DEFAULT 0,
 CONSTRAINT uq_booking_request UNIQUE (customer_id,client_request_id),
 CHECK ((booking_type='ASAP' AND scheduled_at IS NULL) OR (booking_type='SCHEDULED' AND scheduled_at IS NOT NULL)),
 CHECK ((latitude IS NULL AND longitude IS NULL) OR (latitude IS NOT NULL AND longitude IS NOT NULL AND latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180))
);
CREATE INDEX ix_booking_customer_created ON service_bookings(customer_id,created_at DESC,id DESC);
CREATE INDEX ix_booking_customer_status ON service_bookings(customer_id,status,created_at DESC);
CREATE TABLE booking_status_history (
 id uuid PRIMARY KEY, booking_id uuid NOT NULL REFERENCES service_bookings(id),
 previous_status varchar(32), new_status varchar(32) NOT NULL,
 changed_by varchar(255) NOT NULL, changed_at timestamptz NOT NULL, reason varchar(500),
 CHECK (previous_status IS NULL OR previous_status IN ('REQUESTED','CANCELLED')),
 CHECK (new_status IN ('REQUESTED','CANCELLED'))
);
CREATE INDEX ix_booking_history ON booking_status_history(booking_id,changed_at,id);
COMMIT;
