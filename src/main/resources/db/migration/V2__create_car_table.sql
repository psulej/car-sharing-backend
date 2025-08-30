CREATE TABLE car
(
    id            BIGSERIAL PRIMARY KEY,
    brand         VARCHAR(100)   NOT NULL,
    model         VARCHAR(100)   NOT NULL,
    price_per_day NUMERIC(10, 2) NOT NULL,
    status        VARCHAR(20)
);
