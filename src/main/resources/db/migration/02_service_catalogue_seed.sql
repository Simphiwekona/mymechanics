-- Run the entire script against the mymechanics database.
-- Explicit UUIDs and flags also support Hibernate-created tables.
BEGIN;

-- Initial proposed catalogue. Times are planning estimates, not service guarantees.
-- Re-running this seed does not overwrite existing catalogue edits.
INSERT INTO public.service_categories (id, code, name, description, active, display_order) VALUES
                                                                                               (gen_random_uuid(), 'DIAGNOSTICS', 'Diagnostics', 'Investigate symptoms and identify possible faults.', true, 10),
                                                                                               (gen_random_uuid(), 'BATTERY_ELECTRICAL', 'Battery & electrical', 'Battery and basic vehicle electrical services.', true, 20),
                                                                                               (gen_random_uuid(), 'MAINTENANCE', 'Service & maintenance', 'Routine maintenance at a suitable service location.', true, 30),
                                                                                               (gen_random_uuid(), 'BRAKES', 'Brakes', 'Brake inspection and suitable on-site replacement work.', true, 40),
                                                                                               (gen_random_uuid(), 'ENGINE', 'Engine', 'Initial engine assessment and fault investigation.', true, 50),
                                                                                               (gen_random_uuid(), 'COOLING_SYSTEM', 'Cooling system', 'Cooling system inspection and suitable maintenance.', true, 60),
                                                                                               (gen_random_uuid(), 'PRE_PURCHASE', 'Pre-purchase inspection', 'Independent condition assessment for prospective buyers.', true, 70),
                                                                                               (gen_random_uuid(), 'ROADSIDE', 'Roadside assistance', 'Initial assistance at a safe and accessible location; towing is not included.', true, 80)
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.service_catalogue (id, category_id, code, name, description, pricing_model,
                                      estimated_duration_minutes, supports_asap, supports_scheduled, active, display_order)
SELECT gen_random_uuid(), c.id, v.code, v.name, v.description, v.pricing_model,
       v.duration, v.asap, true, true, v.display_order
FROM (VALUES
          ('DIAGNOSTICS', 'OBD_DIAGNOSTICS', 'OBD diagnostics', 'Scan supported vehicle systems for fault codes; interpretation and follow-up may be needed.', 'INSPECTION_QUOTE', 45, true, 10),
          ('DIAGNOSTICS', 'WARNING_LIGHT_DIAGNOSIS', 'Warning light investigation', 'Inspect reported dashboard warnings and advise next steps.', 'INSPECTION_QUOTE', 60, true, 20),
          ('DIAGNOSTICS', 'GENERAL_FAULT_DIAGNOSIS', 'General fault diagnosis', 'Investigate unusual noises, poor performance or unidentified faults.', 'INSPECTION_QUOTE', 60, true, 30),
          ('BATTERY_ELECTRICAL', 'JUMP_START', 'Jump-start assistance', 'Assess battery condition and attempt a safe jump-start if suitable.', 'SERVICE_QUOTE', 30, true, 10),
          ('BATTERY_ELECTRICAL', 'BATTERY_REPLACEMENT', 'Battery replacement', 'Replace a compatible battery, subject to vehicle requirements and parts availability.', 'SERVICE_QUOTE', 45, true, 20),
          ('BATTERY_ELECTRICAL', 'ELECTRICAL_DIAGNOSIS', 'Electrical fault diagnosis', 'Investigate electrical symptoms and advise on required repairs.', 'INSPECTION_QUOTE', 60, true, 30),
          ('MAINTENANCE', 'MINOR_SERVICE', 'Minor service', 'Routine maintenance according to vehicle-specific requirements and agreed scope.', 'SERVICE_QUOTE', 90, false, 10),
          ('MAINTENANCE', 'OIL_FILTER_CHANGE', 'Oil and filter change', 'Replace engine oil and oil filter, with suitable equipment and waste handling.', 'SERVICE_QUOTE', 60, false, 20),
          ('MAINTENANCE', 'AIR_FILTER_REPLACEMENT', 'Air filter replacement', 'Replace a compatible engine air filter.', 'SERVICE_QUOTE', 30, false, 30),
          ('BRAKES', 'BRAKE_INSPECTION', 'Brake inspection', 'Inspect braking components and recommend next steps.', 'INSPECTION_QUOTE', 45, false, 10),
          ('BRAKES', 'BRAKE_PAD_REPLACEMENT', 'Brake pad replacement', 'Replace compatible pads at a safe equipped worksite, subject to assessment.', 'SERVICE_QUOTE', 90, false, 20),
          ('BRAKES', 'BRAKE_DISC_REPLACEMENT', 'Brake disc replacement', 'Replace compatible discs at a safe equipped worksite, subject to assessment.', 'SERVICE_QUOTE', 120, false, 30),
          ('ENGINE', 'ENGINE_INSPECTION', 'Engine inspection', 'Inspect engine symptoms and recommend repair or workshop referral.', 'INSPECTION_QUOTE', 60, true, 10),
          ('ENGINE', 'OIL_LEAK_DIAGNOSIS', 'Oil leak investigation', 'Locate likely leak sources and advise on repair options.', 'INSPECTION_QUOTE', 60, false, 20),
          ('ENGINE', 'STARTING_PROBLEM', 'Starting problem diagnosis', 'Investigate starting issues and recommend suitable assistance.', 'INSPECTION_QUOTE', 60, true, 30),
          ('COOLING_SYSTEM', 'OVERHEATING_DIAGNOSIS', 'Overheating diagnosis', 'Assess overheating symptoms once safe; refer for towing or workshop repairs if needed.', 'INSPECTION_QUOTE', 60, true, 10),
          ('COOLING_SYSTEM', 'COOLANT_LEAK_INSPECTION', 'Coolant leak inspection', 'Inspect likely leak sources once the vehicle is safe to assess.', 'INSPECTION_QUOTE', 60, false, 20),
          ('COOLING_SYSTEM', 'COOLANT_REPLACEMENT', 'Coolant replacement', 'Replace suitable coolant according to vehicle requirements at a suitable worksite.', 'SERVICE_QUOTE', 60, false, 30),
          ('PRE_PURCHASE', 'USED_VEHICLE_INSPECTION', 'Used vehicle inspection', 'Inspect accessible vehicle components and report observed condition; not a roadworthiness certificate.', 'INSPECTION_QUOTE', 90, false, 10),
          ('PRE_PURCHASE', 'PRE_PURCHASE_SCAN', 'Pre-purchase diagnostic scan', 'Scan supported vehicle systems and report observed fault codes.', 'INSPECTION_QUOTE', 45, false, 20),
          ('ROADSIDE', 'BREAKDOWN_ASSESSMENT', 'Breakdown assessment', 'Assess a breakdown and recommend on-site assistance or towing referral.', 'INSPECTION_QUOTE', 60, true, 10),
          ('ROADSIDE', 'SPARE_WHEEL_FITTING', 'Spare wheel fitting', 'Fit a suitable usable spare wheel where the vehicle and location allow safe work.', 'SERVICE_QUOTE', 30, true, 20),
          ('ROADSIDE', 'NO_START_ASSESSMENT', 'No-start assessment', 'Assess a stranded vehicle that will not start and recommend next steps.', 'INSPECTION_QUOTE', 60, true, 30)
     ) AS v(category_code, code, name, description, pricing_model, duration, asap, display_order)
         JOIN public.service_categories c ON c.code = v.category_code
ON CONFLICT (code) DO NOTHING;

COMMIT;

SELECT count(*) AS category_count FROM public.service_categories;
SELECT count(*) AS service_count FROM public.service_catalogue;
