import { useCallback, useId } from 'react'
import { api } from '../api/cliente'
import {
    BARRIOS_POR_COMUNA,
    COMUNAS,
    comunaDelBarrio,
    SIN_NUMERO,
    sinTildes,
    TODOS_LOS_BARRIOS
} from '../api/ubicaciones'
import useDatos from '../hooks/useDatos'

function CamposUbicacion({ valor, onChange, obligatoria = true }) {
    const idCalles = useId()
    const cargarCalles = useCallback(() => api.get('/api/ubicaciones'), [])
    const ubicaciones = useDatos(cargarCalles)

    // Calles ya registradas, para elegirlas en lugar de escribirlas de nuevo.
    const calles = [...new Map(
        (ubicaciones.datos ?? [])
            .filter((u) => u.calle)
            .map((u) => [sinTildes(u.calle).replace(/\./g, ''), u.calle])
    ).values()].sort((a, b) => a.localeCompare(b, 'es'))

    const sinNumero = valor.numero === SIN_NUMERO

    const cambiar = (campo) => (evento) =>
        onChange({ ...valor, [campo]: evento.target.value })

    const cambiarAltura = (evento) => {
        const soloNumeros = evento.target.value.replace(/\D/g, '').slice(0, 6)
        onChange({ ...valor, numero: soloNumeros })
    }

    const cambiarTipoAltura = (evento) => {
        onChange({
            ...valor,
            numero: evento.target.value === SIN_NUMERO ? SIN_NUMERO : ''
        })
    }

    const cambiarComuna = (evento) => {
        const comuna = evento.target.value
        const barrios = BARRIOS_POR_COMUNA[comuna] ?? []

        onChange({
            ...valor,
            comuna,
            barrio: barrios.includes(valor.barrio) ? valor.barrio : ''
        })
    }

    const cambiarBarrio = (evento) => {
        const barrio = evento.target.value

        onChange({
            ...valor,
            barrio,
            comuna: barrio ? comunaDelBarrio(barrio) : valor.comuna
        })
    }

    const ordenarCalle = () => {
        const limpia = valor.calle.trim().replace(/\s+/g, ' ')
        const existente = calles.find(
            (calle) => sinTildes(calle).replace(/\./g, '') === sinTildes(limpia).replace(/\./g, '')
        )

        if ((existente ?? limpia) !== valor.calle) {
            onChange({ ...valor, calle: existente ?? limpia })
        }
    }

    const barriosVisibles = valor.comuna
        ? BARRIOS_POR_COMUNA[valor.comuna] ?? []
        : TODOS_LOS_BARRIOS

    return (
        <>
            <div className="col-md-6">
                <label className="form-label">Calle</label>
                <input
                    className="form-control"
                    value={valor.calle}
                    onChange={cambiar('calle')}
                    onBlur={ordenarCalle}
                    list={idCalles}
                    required={obligatoria}
                    maxLength={150}
                    autoComplete="off"
                    placeholder="Ej.: Av. Rivadavia"
                />
                <datalist id={idCalles}>
                    {calles.map((calle) => (
                        <option key={calle} value={calle} />
                    ))}
                </datalist>
            </div>

            <div className="col-md-3 col-6">
                <label className="form-label">Altura</label>
                <div className="input-group">
                    <input
                        className="form-control"
                        value={sinNumero ? SIN_NUMERO : valor.numero}
                        onChange={cambiarAltura}
                        inputMode="numeric"
                        pattern="\d+|S/N"
                        title="Solo números"
                        disabled={sinNumero}
                        required={obligatoria}
                        aria-label="Altura"
                    />
                    <select
                        className="form-select flex-grow-0 w-auto"
                        value={sinNumero ? SIN_NUMERO : 'NUMERO'}
                        onChange={cambiarTipoAltura}
                        aria-label="Tipo de altura"
                    >
                        <option value="NUMERO">N.º</option>
                        <option value={SIN_NUMERO}>S/N</option>
                    </select>
                </div>
            </div>

            <div className="col-md-3 col-6">
                <label className="form-label">Comuna</label>
                <select
                    className="form-select"
                    value={valor.comuna}
                    onChange={cambiarComuna}
                    required={obligatoria}
                >
                    <option value="">Seleccionar</option>
                    {COMUNAS.map((comuna) => (
                        <option key={comuna} value={comuna}>
                            Comuna {comuna}
                        </option>
                    ))}
                </select>
            </div>

            <div className="col-md-6">
                <label className="form-label">Barrio</label>
                <select
                    className="form-select"
                    value={valor.barrio}
                    onChange={cambiarBarrio}
                    required={obligatoria}
                >
                    <option value="">Seleccionar barrio</option>
                    {barriosVisibles.map((barrio) => (
                        <option key={barrio} value={barrio}>
                            {barrio}
                        </option>
                    ))}
                </select>
            </div>

            <div className="col-md-6">
                <label className="form-label">Referencia</label>
                <input
                    className="form-control"
                    value={valor.referencia}
                    onChange={cambiar('referencia')}
                    maxLength={255}
                    placeholder="Entre calles, frente a..."
                />
            </div>
        </>
    )
}

export default CamposUbicacion
