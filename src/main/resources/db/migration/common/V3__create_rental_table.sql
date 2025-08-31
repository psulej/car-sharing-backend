CREATE TABLE rental
(
    id          BIGSERIAL PRIMARY KEY,
    car_id      BIGINT         NOT NULL REFERENCES car (id),
    client_id   BIGINT         NOT NULL REFERENCES client (id),
    rent_start  TIMESTAMPTZ    NOT NULL,
    rent_end    TIMESTAMPTZ    NOT NULL,
    total_price NUMERIC(12, 2) NOT NULL
);
