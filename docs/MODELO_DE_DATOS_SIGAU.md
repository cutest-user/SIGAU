
digraph SIGAU {

    graph [
        rankdir=TB,
        bgcolor="white",
        pad="0.3",
        nodesep="0.35",
        ranksep="0.65",
        splines=ortho,
        overlap=false,
        fontname="Arial",
        labelloc="t",
        label="MODELO DE DATOS - SIGAU",
        fontsize=20
    ];

    node [
        shape=plaintext,
        fontname="Arial",
        fontsize=10
    ];

    edge [
        color="#555555",
        penwidth=1,
        arrowsize=0.7,
        fontname="Arial",
        fontsize=9,
        labelfontsize=9,
        labeldistance=1.5
    ];

    // =========================
    // TABLAS
    // =========================

    ROL [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>ROL</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">UK · nombre</TD></TR>
            <TR><TD ALIGN="LEFT">descripcion</TD></TR>
        </TABLE>
    >];

    USUARIO [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>USUARIO</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">nombre</TD></TR>
            <TR><TD ALIGN="LEFT">apellido</TD></TR>
            <TR><TD ALIGN="LEFT">UK · email</TD></TR>
            <TR><TD ALIGN="LEFT">password_hash</TD></TR>
            <TR><TD ALIGN="LEFT">FK · rol_id</TD></TR>
            <TR><TD ALIGN="LEFT">activo</TD></TR>
        </TABLE>
    >];

    UBICACION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>UBICACION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">calle</TD></TR>
            <TR><TD ALIGN="LEFT">numero</TD></TR>
            <TR><TD ALIGN="LEFT">barrio</TD></TR>
            <TR><TD ALIGN="LEFT">comuna</TD></TR>
            <TR><TD ALIGN="LEFT">referencia</TD></TR>
        </TABLE>
    >];

    EJEMPLAR [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>EJEMPLAR</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">especie</TD></TR>
            <TR><TD ALIGN="LEFT">altura</TD></TR>
            <TR><TD ALIGN="LEFT">dap</TD></TR>
            <TR><TD ALIGN="LEFT">FK · ubicacion_id</TD></TR>
            <TR><TD ALIGN="LEFT">estado</TD></TR>
            <TR><TD ALIGN="LEFT">fecha_alta</TD></TR>
            <TR><TD ALIGN="LEFT">observaciones</TD></TR>
        </TABLE>
    >];

    ORIGEN_DEMANDA [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>ORIGEN_DEMANDA</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">UK · nombre</TD></TR>
            <TR><TD ALIGN="LEFT">descripcion</TD></TR>
        </TABLE>
    >];

    DEMANDA [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>DEMANDA</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · origen_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · usuario_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · ubicacion_id</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
            <TR><TD ALIGN="LEFT">motivo</TD></TR>
            <TR><TD ALIGN="LEFT">descripcion</TD></TR>
            <TR><TD ALIGN="LEFT">estado</TD></TR>
            <TR><TD ALIGN="LEFT">prioridad</TD></TR>
            <TR><TD ALIGN="LEFT">fecha_cierre</TD></TR>
            <TR><TD ALIGN="LEFT">observaciones</TD></TR>
        </TABLE>
    >];

    DEMANDA_EJEMPLAR [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>DEMANDA_EJEMPLAR</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK, FK · demanda_id</TD></TR>
            <TR><TD ALIGN="LEFT">PK, FK · ejemplar_id</TD></TR>
            <TR><TD ALIGN="LEFT">fecha_asociacion</TD></TR>
            <TR><TD ALIGN="LEFT">observacion</TD></TR>
        </TABLE>
    >];

    INSPECCION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>INSPECCION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · ejemplar_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · inspector_id</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
            <TR><TD ALIGN="LEFT">especie_identificada</TD></TR>
            <TR><TD ALIGN="LEFT">altura</TD></TR>
            <TR><TD ALIGN="LEFT">dap</TD></TR>
            <TR><TD ALIGN="LEFT">diagnostico</TD></TR>
            <TR><TD ALIGN="LEFT">observaciones</TD></TR>
            <TR><TD ALIGN="LEFT">estado</TD></TR>
        </TABLE>
    >];

    INSPECCION_DEMANDA [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>INSPECCION_DEMANDA</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK, FK · inspeccion_id</TD></TR>
            <TR><TD ALIGN="LEFT">PK, FK · demanda_id</TD></TR>
        </TABLE>
    >];

    EVIDENCIA_INSPECCION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>EVIDENCIA_INSPECCION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · inspeccion_id</TD></TR>
            <TR><TD ALIGN="LEFT">url</TD></TR>
            <TR><TD ALIGN="LEFT">descripcion</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
        </TABLE>
    >];

    TIPO_INTERVENCION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>TIPO_INTERVENCION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">UK · nombre</TD></TR>
            <TR><TD ALIGN="LEFT">descripcion</TD></TR>
        </TABLE>
    >];

    INTERVENCION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>INTERVENCION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · demanda_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · ejemplar_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · tipo_intervencion_id</TD></TR>
            <TR><TD ALIGN="LEFT">estado</TD></TR>
            <TR><TD ALIGN="LEFT">fecha_planificada</TD></TR>
            <TR><TD ALIGN="LEFT">fecha_ejecucion</TD></TR>
            <TR><TD ALIGN="LEFT">FK · intervencion_previa_id</TD></TR>
            <TR><TD ALIGN="LEFT">observaciones</TD></TR>
        </TABLE>
    >];

    EVIDENCIA_INTERVENCION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>EVIDENCIA_INTERVENCION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · intervencion_id</TD></TR>
            <TR><TD ALIGN="LEFT">url</TD></TR>
            <TR><TD ALIGN="LEFT">descripcion</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
        </TABLE>
    >];

    VERIFICACION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>VERIFICACION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · intervencion_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · usuario_id</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
            <TR><TD ALIGN="LEFT">resultado</TD></TR>
            <TR><TD ALIGN="LEFT">evidencia</TD></TR>
            <TR><TD ALIGN="LEFT">observaciones</TD></TR>
        </TABLE>
    >];

    CERTIFICACION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>CERTIFICACION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK, UK · demanda_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · usuario_id</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
            <TR><TD ALIGN="LEFT">estado</TD></TR>
            <TR><TD ALIGN="LEFT">observaciones</TD></TR>
        </TABLE>
    >];

    DERIVACION [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>DERIVACION</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · demanda_id</TD></TR>
            <TR><TD ALIGN="LEFT">FK · usuario_id</TD></TR>
            <TR><TD ALIGN="LEFT">sistema_destino</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
            <TR><TD ALIGN="LEFT">estado</TD></TR>
            <TR><TD ALIGN="LEFT">referencia_externa</TD></TR>
            <TR><TD ALIGN="LEFT">observaciones</TD></TR>
        </TABLE>
    >];

    HISTORIAL [label=<
        <TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" COLOR="#777777">
            <TR><TD BGCOLOR="#E8E8E8"><B>HISTORIAL</B></TD></TR>
            <TR><TD ALIGN="LEFT">PK · id</TD></TR>
            <TR><TD ALIGN="LEFT">entidad</TD></TR>
            <TR><TD ALIGN="LEFT">entidad_id (referencia polimorfica)</TD></TR>
            <TR><TD ALIGN="LEFT">FK · intervencion_id</TD></TR>
            <TR><TD ALIGN="LEFT">estado_anterior</TD></TR>
            <TR><TD ALIGN="LEFT">estado_nuevo</TD></TR>
            <TR><TD ALIGN="LEFT">FK · usuario_id</TD></TR>
            <TR><TD ALIGN="LEFT">fecha</TD></TR>
            <TR><TD ALIGN="LEFT">observacion</TD></TR>
        </TABLE>
    >];

    // =========================
    // RELACIONES Y CARDINALIDADES
    // =========================

    ROL -> USUARIO [taillabel="1", headlabel="0..N", label="asigna"];

    UBICACION -> EJEMPLAR [taillabel="0..1", headlabel="0..N", label="ubica"];
    UBICACION -> DEMANDA [taillabel="0..1", headlabel="0..N", label="referencia"];

    ORIGEN_DEMANDA -> DEMANDA [taillabel="1", headlabel="0..N", label="origina"];
    USUARIO -> DEMANDA [taillabel="1", headlabel="0..N", label="registra"];

    DEMANDA -> DEMANDA_EJEMPLAR [taillabel="1", headlabel="0..N", label="relaciona"];
    EJEMPLAR -> DEMANDA_EJEMPLAR [taillabel="1", headlabel="0..N", label="relaciona"];

    EJEMPLAR -> INSPECCION [taillabel="1", headlabel="0..N", label="recibe"];
    USUARIO -> INSPECCION [taillabel="1", headlabel="0..N", label="realiza"];

    INSPECCION -> INSPECCION_DEMANDA [taillabel="1", headlabel="0..N", label="relaciona"];
    DEMANDA -> INSPECCION_DEMANDA [taillabel="1", headlabel="0..N", label="relaciona"];

    INSPECCION -> EVIDENCIA_INSPECCION [taillabel="1", headlabel="0..N", label="contiene"];

    DEMANDA -> INTERVENCION [taillabel="1", headlabel="0..N", label="requiere"];
    EJEMPLAR -> INTERVENCION [taillabel="1", headlabel="0..N", label="recibe"];
    TIPO_INTERVENCION -> INTERVENCION [taillabel="1", headlabel="0..N", label="clasifica"];

    INTERVENCION -> INTERVENCION [taillabel="0..1", headlabel="0..N", label="antecede a"];
    INTERVENCION -> EVIDENCIA_INTERVENCION [taillabel="1", headlabel="0..N", label="contiene"];

    INTERVENCION -> VERIFICACION [taillabel="1", headlabel="0..N", label="recibe"];
    USUARIO -> VERIFICACION [taillabel="1", headlabel="0..N", label="realiza"];

    DEMANDA -> CERTIFICACION [taillabel="1", headlabel="0..1", label="genera"];
    USUARIO -> CERTIFICACION [taillabel="1", headlabel="0..N", label="registra"];

    DEMANDA -> DERIVACION [taillabel="1", headlabel="0..N", label="genera"];
    USUARIO -> DERIVACION [taillabel="1", headlabel="0..N", label="registra"];

    INTERVENCION -> HISTORIAL [taillabel="0..1", headlabel="0..N", label="referencia"];
    USUARIO -> HISTORIAL [taillabel="1", headlabel="0..N", label="registra"];
}
