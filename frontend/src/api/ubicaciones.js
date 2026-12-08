import { api } from './cliente'

export const SIN_NUMERO = 'S/N'

export const UBICACION_VACIA = {
    calle: '',
    numero: '',
    barrio: '',
    comuna: '',
    referencia: ''
}

// Barrios oficiales de la Ciudad de Buenos Aires por comuna.
export const BARRIOS_POR_COMUNA = {
    1: ['Retiro', 'San Nicolás', 'Puerto Madero', 'San Telmo', 'Monserrat', 'Constitución'],
    2: ['Recoleta'],
    3: ['Balvanera', 'San Cristóbal'],
    4: ['La Boca', 'Barracas', 'Parque Patricios', 'Nueva Pompeya'],
    5: ['Almagro', 'Boedo'],
    6: ['Caballito'],
    7: ['Flores', 'Parque Chacabuco'],
    8: ['Villa Soldati', 'Villa Riachuelo', 'Villa Lugano'],
    9: ['Liniers', 'Mataderos', 'Parque Avellaneda'],
    10: ['Villa Real', 'Monte Castro', 'Versalles', 'Floresta', 'Vélez Sarsfield', 'Villa Luro'],
    11: ['Villa General Mitre', 'Villa Devoto', 'Villa del Parque', 'Villa Santa Rita'],
    12: ['Coghlan', 'Saavedra', 'Villa Urquiza', 'Villa Pueyrredón'],
    13: ['Núñez', 'Belgrano', 'Colegiales'],
    14: ['Palermo'],
    15: ['Chacarita', 'Villa Crespo', 'La Paternal', 'Villa Ortúzar', 'Agronomía', 'Parque Chas']
}

export const COMUNAS = Object.keys(BARRIOS_POR_COMUNA)

export const TODOS_LOS_BARRIOS = Object.values(BARRIOS_POR_COMUNA)
    .flat()
    .sort((a, b) => a.localeCompare(b, 'es'))

export function comunaDelBarrio(barrio) {
    return COMUNAS.find((comuna) => BARRIOS_POR_COMUNA[comuna].includes(barrio)) ?? ''
}

export function sinTildes(texto) {
    return (texto ?? '')
        .normalize('NFD')
        .replace(/[̀-ͯ]/g, '')
        .toLowerCase()
}

// Devuelve el barrio con su nombre oficial aunque esté escrito distinto.
export function barrioOficial(texto) {
    const buscado = sinTildes(texto).trim()
    return TODOS_LOS_BARRIOS.find((barrio) => sinTildes(barrio) === buscado) ?? ''
}

export function ubicacionParaFormulario(ubicacion) {
    if (!ubicacion) return UBICACION_VACIA

    const barrio = barrioOficial(ubicacion.barrio)
    const comuna = String(ubicacion.comuna ?? '').replace(/\D/g, '')

    return {
        calle: ubicacion.calle ?? '',
        numero: ubicacion.numero ?? '',
        barrio,
        comuna: comuna || comunaDelBarrio(barrio),
        referencia: ubicacion.referencia ?? ''
    }
}

export function guardarUbicacion(valores) {
    return api.post('/api/ubicaciones', {
        calle: valores.calle.trim().replace(/\s+/g, ' '),
        numero: valores.numero || null,
        barrio: valores.barrio || null,
        comuna: valores.comuna || null,
        referencia: valores.referencia.trim() || null
    })
}
