CREATE DATABASE lentePro;
USE lentePro;


CREATE TABLE cliente (
                         rut_cli NUMERIC(11) NOT  NULL,
                         dv_cli CHAR(1) NOT NULL,
                         nombre_cli VARCHAR(30) NOT NULL,
                         ap_pa_cli VARCHAR(30) NOT NULL,
                         ap_ma_cli VARCHAR(30),
                         celular_cli NUMERIC(10),
                         CONSTRAINT PK_RUT_CLI PRIMARY KEY(rut_cli),
                         CONSTRAINT UN_RUT_CLI UNIQUE(rut_cli),
                         CONSTRAINT CK_DV_CLI CHECK(dv_cli IN ('K', '1', '2', '3', '4', '5', '6', '7', '8', '9', '0') )

);

CREATE TABLE tipo_equipo(
                            id_tp_equi NUMERIC(1) NOT NULL,
                            des_equi VARCHAR(30) NOT NULL,

                            CONSTRAINT PK_IDT_TPEQ PRIMARY KEY(id_tp_equi)
);

CREATE TABLE equipo(
                       id_equi VARCHAR(4) NOT NULL,
                       id_tp_equi NUMERIC(1) NOT NULL,
                       rut_cli NUMERIC(11) NOT  NULL,
                       marca_equi VARCHAR(30) NOT NULL,
                       modelo_equi VARCHAR(30) NOT NULL,
                       estado_equi VARCHAR(30) NOT NULL,
                       dias_arriendo_equi NUMERIC (2) NOT NULL,
                       mega_pixeles NUMERIC(3),
                       tipo_lente VARCHAR (30),
                       potencia_watts NUMERIC (4),
                       tipo_luz VARCHAR(30),

                       CONSTRAINT PK_IDE_EQUI PRIMARY KEY (id_equi),
                       CONSTRAINT FK_IDT_EQUI FOREIGN KEY (id_tp_equi) REFERENCES tipo_equipo (id_tp_equi),
                       CONSTRAINT FK_RUT_EQUI FOREIGN KEY (rut_cli) REFERENCES cliente (rut_cli),
                       CONSTRAINT CK_ESTADO_EQUI CHECK(estado_equi IN ('Reservado', 'En uso', 'En revisión', 'Devuelto')),
                       CONSTRAINT CK_DIAS_EQUI CHECK(dias_arriendo_equi BETWEEN 1 AND 30),
                       CONSTRAINT CK_MEGAP_EQUI CHECK(mega_pixeles BETWEEN 12 AND 100),
                       CONSTRAINT CK_TPLE_EQUI CHECK(tipo_lente IN('Angular', 'Retrato', 'Teleobjetivo')),
                       CONSTRAINT CK_POW_EQUI CHECK(potencia_watts BETWEEN 50 AND 1000),
                       CONSTRAINT CK_TPLU_EQUI CHECK(tipo_luz IN ('Cálida', 'Fría', 'RGB'))

);

INSERT INTO tipo_equipo (id_tp_equi, des_equi) VALUES (1, 'Cámara');
INSERT INTO tipo_equipo (id_tp_equi, des_equi) VALUES (2, 'Foco');
