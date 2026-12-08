USE sigau;

-- Roles
INSERT INTO rol (nombre, descripcion) VALUES
('INSPECTOR', 'Inspector de arbolado'),
('ADMINISTRATIVO', 'Personal administrativo'),
('ADMINISTRADOR', 'Administrador del sistema');


-- Orígenes de demanda
INSERT INTO origen_demanda (nombre, descripcion) VALUES
('RECLAMO_147', 'Reclamo 147'),
('EMERGENCIA', 'Emergencia 103'),
('GERENCIA', 'Gerencia'),
('OFICIO', 'Oficio');


-- Tipos de intervención
INSERT INTO tipo_intervencion (nombre, descripcion) VALUES
('PODA', 'Poda aérea'),
('EXTRACCION', 'Extracción'),
('PLANTACION', 'Plantación'),
('APERTURA_PLANTERA', 'Apertura de plantera'),
('CORTE_RAIZ', 'Corte de raíz'),
('EXTRACCION_CEPA', 'Extracción de cepa'),
('REPARACION_VEREDA', 'Reparación de vereda');
