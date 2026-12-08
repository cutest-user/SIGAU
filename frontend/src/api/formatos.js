// Textos para mostrar en pantalla en lugar de los valores que se guardan en la base.
const ETIQUETAS = {
    INGRESADA: 'Ingresada',
    EN_GESTION: 'En gestión',
    CERTIFICADA: 'Certificada',
    CANCELADA: 'Cancelada',
    PENDIENTE: 'Pendiente',
    PLANIFICADA: 'Planificada',
    EN_EJECUCION: 'En ejecución',
    REALIZADA: 'Realizada',
    ACTIVO: 'Activo',
    EXTRAIDO: 'Extraído',
    APROBADA: 'Aprobado',
    NO_APROBADA: 'No aprobado',
    OBSERVADA: 'No aprobado',
    DERIVADO: 'Derivado',
    ALTA: 'Alta',
    MEDIA: 'Media',
    BAJA: 'Baja',

    RECLAMO_147: 'Reclamo 147',
    GERENCIA: 'Gerencia',
    EMERGENCIA: 'Emergencia 103',
    OFICIO: 'Oficio',
    PLANIFICACION: 'Planificación de mantenimiento',

    PODA: 'Poda aérea',
    EXTRACCION: 'Extracción',
    PLANTACION: 'Plantación',
    APERTURA_PLANTERA: 'Apertura de plantera',
    CORTE_RAIZ: 'Corte de raíz',
    EXTRACCION_CEPA: 'Extracción de cepa',
    REPARACION_VEREDA: 'Reparación de vereda',

    147: 'Sistema 147',
    SAP: 'SAP',
    ARBOPEDIA: 'Arbopedia',

    'SIN DATO': 'Sin dato'
}

// Especies frecuentes del arbolado porteño, para elegir sin tener que escribirlas.
export const ESPECIES_FRECUENTES = [
    'Acacia de Constantinopla',
    'Aguaribay',
    'Arce',
    'Árbol del cielo',
    'Braquiquito',
    'Catalpa',
    'Ceibo',
    'Ciruelo de jardín',
    'Crespón',
    'Eucalipto',
    'Fresno americano',
    'Fresno europeo',
    'Jacarandá',
    'Lapacho rosado',
    'Ligustrina',
    'Ligustro',
    'Liquidámbar',
    'Magnolia',
    'Morera',
    'Olmo',
    'Palmera pindó',
    'Palo borracho',
    'Palto',
    'Paraíso',
    'Plátano',
    'Sófora',
    'Tilo',
    'Timbó',
    'Tipa'
]

export const DIAGNOSTICOS = [
    'Buen estado',
    'Estado regular',
    'Mal estado',
    'Árbol seco',
    'Riesgo de caída',
    'Ramas secas o quebradas',
    'Inclinación pronunciada',
    'Ahuecamiento o pudrición del tronco',
    'Raíces que levantan la vereda',
    'Daño en raíces',
    'Plagas o enfermedad',
    'Interferencia con cableado',
    'Interferencia con luminaria o señalización',
    'Cepa remanente',
    'Plantera vacía',
    'Otro (detallar en observaciones)'
]

// Une las especies frecuentes con las ya cargadas, sin repetir.
export function listaDeEspecies(ejemplares = []) {
    const clave = (texto) => texto
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim()

    const cargadas = ejemplares.map((e) => e.especie).filter(Boolean)
    const vistas = new Map()

    for (const especie of [...ESPECIES_FRECUENTES, ...cargadas]) {
        if (!vistas.has(clave(especie))) vistas.set(clave(especie), especie)
    }

    return [...vistas.values()].sort((a, b) => a.localeCompare(b, 'es'))
}

export const ROLES = {
    1: 'Inspector',
    2: 'Personal Administrativo',
    3: 'Administrador'
}

// Fecha local en formato AAAA-MM-DD, para los campos de tipo fecha.
export function fechaDeHoy() {
    const fecha = new Date()
    fecha.setMinutes(fecha.getMinutes() - fecha.getTimezoneOffset())
    return fecha.toISOString().slice(0, 10)
}

export function formatearFecha(valor) {
    if (!valor) return '—'

    const texto = String(valor)

    if (/^\d{4}-\d{2}-\d{2}$/.test(texto)) {
        const [anio, mes, dia] = texto.split('-')
        return `${dia}/${mes}/${anio}`
    }

    const fecha = new Date(texto)

    if (Number.isNaN(fecha.getTime())) return '—'

    return fecha.toLocaleDateString('es-AR')
}

export function textoUbicacion(ubicacion) {
    if (!ubicacion) return 'Sin ubicación'

    const calle = [ubicacion.calle, ubicacion.numero].filter(Boolean).join(' ')
    const zona = [ubicacion.barrio, ubicacion.comuna && `Comuna ${ubicacion.comuna}`]
        .filter(Boolean)
        .join(', ')

    return [calle, zona].filter(Boolean).join(' · ') || 'Sin ubicación'
}

export function nombreCompleto(usuario) {
    if (!usuario) return '—'

    return [usuario.nombre, usuario.apellido].filter(Boolean).join(' ')
}

export function textoEstado(estado) {
    if (estado === null || estado === undefined || estado === '') return '—'

    if (ETIQUETAS[estado]) return ETIQUETAS[estado]

    const texto = String(estado).replaceAll('_', ' ').toLowerCase()

    return texto.charAt(0).toUpperCase() + texto.slice(1)
}

export function textoOrigen(origen) {
    if (!origen) return '—'

    return ETIQUETAS[origen.nombre] ?? origen.descripcion ?? textoEstado(origen.nombre)
}

export function textoTipo(tipo) {
    if (!tipo) return '—'

    return ETIQUETAS[tipo.nombre] ?? tipo.descripcion ?? textoEstado(tipo.nombre)
}

export function textoRol(rolId) {
    return ROLES[rolId] ?? '—'
}
