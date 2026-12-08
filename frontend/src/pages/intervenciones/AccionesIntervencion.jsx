import { useState } from 'react'
import { api } from '../../api/cliente'
import { fechaDeHoy } from '../../api/formatos'
import useAccion from '../../hooks/useAccion'

// El orden es fijo: se carga la fecha prevista, después se inicia y recién
// entonces se marca como realizada.
function AccionesIntervencion({ intervencion, onCambio }) {
    const [fecha, setFecha] = useState('')
    const { ejecutar, error, enviando } = useAccion(onCambio)
    const { estado } = intervencion
    const tieneFecha = Boolean(intervencion.fechaPlanificada)

    if (estado === 'REALIZADA' || estado === 'CANCELADA') return null

    const cambiar = (nuevoEstado, extra = {}) =>
        ejecutar(() => api.patch(
            `/api/intervenciones/${intervencion.id}/estado`,
            { estado: nuevoEstado, ...extra }
        ))

    const cancelar = () => {
        if (window.confirm(`¿Cancelar la intervención #${intervencion.id}?`)) {
            cambiar('CANCELADA')
        }
    }

    return (
        <div className="d-flex flex-wrap gap-1 align-items-center">
            {estado === 'PENDIENTE' && (
                <>
                    <input
                        type="date"
                        className="form-control form-control-sm w-auto"
                        value={fecha}
                        min={fechaDeHoy()}
                        onChange={(e) => setFecha(e.target.value)}
                        aria-label="Fecha prevista"
                    />
                    <button
                        className="btn btn-sm btn-outline-info"
                        type="button"
                        disabled={enviando || !(fecha || intervencion.fechaPlanificada)}
                        onClick={() => cambiar('PLANIFICADA', { fechaPlanificada: fecha || undefined })}
                    >
                        Planificar
                    </button>
                </>
            )}

            {(estado === 'PENDIENTE' || estado === 'PLANIFICADA') && (
                <button
                    className="btn btn-sm btn-outline-warning"
                    type="button"
                    disabled={enviando || !tieneFecha}
                    title={tieneFecha ? '' : 'Primero hay que cargar la fecha prevista'}
                    onClick={() => cambiar('EN_EJECUCION')}
                >
                    Iniciar
                </button>
            )}

            {estado === 'EN_EJECUCION' && (
                <button
                    className="btn btn-sm btn-outline-success"
                    type="button"
                    disabled={enviando || !tieneFecha}
                    title={tieneFecha ? '' : 'Primero hay que cargar la fecha prevista'}
                    onClick={() => cambiar('REALIZADA')}
                >
                    Realizada
                </button>
            )}

            <button
                className="btn btn-sm btn-outline-danger"
                type="button"
                disabled={enviando}
                onClick={cancelar}
            >
                Cancelar
            </button>

            {!tieneFecha && (
                <div className="text-secondary small w-100">
                    Cargá la fecha prevista y planificá para poder iniciarla.
                </div>
            )}

            {error && <div className="text-danger small w-100">{error}</div>}
        </div>
    )
}

export default AccionesIntervencion
