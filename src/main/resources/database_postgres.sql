BEGIN;

CREATE TABLE establecimiento (
    id UUID PRIMARY KEY,
    nombre TEXT NOT NULL CHECK (btrim(nombre) <> ''),
    calle TEXT,
    manzana TEXT,
    lote TEXT,
    CONSTRAINT establecimiento_direccion_valida CHECK (
        coalesce(btrim(calle), '') <> '' OR coalesce(btrim(manzana), '') <> '' OR coalesce(btrim(lote), '') <> ''
    )
);

CREATE TABLE administrador (
    cedula TEXT PRIMARY KEY CHECK (cedula ~ '^[0-9]+$'),
    correo TEXT NOT NULL UNIQUE,
    hash_contrasena TEXT NOT NULL CHECK (btrim(hash_contrasena) <> ''),
    establecimiento_id UUID NOT NULL UNIQUE REFERENCES establecimiento (id)
);

CREATE TABLE producto (
    id UUID PRIMARY KEY,
    establecimiento_id UUID NOT NULL REFERENCES establecimiento (id),
    codigo_barras TEXT NOT NULL CHECK (btrim(codigo_barras) <> ''),
    nombre TEXT NOT NULL CHECK (btrim(nombre) <> ''),
    marca TEXT NOT NULL CHECK (btrim(marca) <> ''),
    precio_venta NUMERIC NOT NULL CHECK (
        precio_venta >= 0 AND precio_venta < 'Infinity'::numeric AND precio_venta = trunc(precio_venta, 1)
    ),
    UNIQUE (establecimiento_id, codigo_barras),
    UNIQUE (establecimiento_id, id)
);

CREATE TABLE venta (
    id UUID PRIMARY KEY,
    establecimiento_id UUID NOT NULL REFERENCES establecimiento (id),
    fecha TIMESTAMPTZ NOT NULL,
    total NUMERIC NOT NULL CHECK (total >= 0 AND total < 'Infinity'::numeric AND total = trunc(total, 1)),
    UNIQUE (establecimiento_id, id)
);

CREATE INDEX venta_historial_idx ON venta (establecimiento_id, fecha DESC, id DESC);

CREATE TABLE detalle_venta (
    id UUID PRIMARY KEY,
    establecimiento_id UUID NOT NULL,
    venta_id UUID NOT NULL,
    producto_id UUID NOT NULL,
    orden INTEGER NOT NULL CHECK (orden >= 0),
    cantidad NUMERIC NOT NULL CHECK (
        cantidad > 0 AND cantidad < 'Infinity'::numeric AND cantidad = trunc(cantidad, 1)
    ),
    precio_unitario NUMERIC NOT NULL CHECK (
        precio_unitario >= 0 AND precio_unitario < 'Infinity'::numeric AND precio_unitario = trunc(precio_unitario, 1)
    ),
    subtotal NUMERIC NOT NULL CHECK (subtotal = ceil(cantidad * precio_unitario * 10) / 10),
    UNIQUE (establecimiento_id, venta_id, orden),
    FOREIGN KEY (establecimiento_id, venta_id) REFERENCES venta (establecimiento_id, id),
    FOREIGN KEY (establecimiento_id, producto_id) REFERENCES producto (establecimiento_id, id)
);

CREATE INDEX detalle_venta_producto_idx ON detalle_venta (establecimiento_id, producto_id);

COMMIT;
