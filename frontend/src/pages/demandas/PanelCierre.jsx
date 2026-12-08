import { useState } from 'react'
import { api } from '../../api/cliente'
import { formatearFecha, nombreCompleto, textoEstado, textoTipo } from '../../api/formatos'
import Alerta from '../../components/Alerta'
import InsigniaEstado from '../../components/InsigniaEstado'
import useAccion from '../../hooks/useAccion'

const SISTEMAS = [
    { valor: '147', texto: 'Sistema 147' },
    { valor: 'SAP', texto: 'SAP' },
    { valor: 'ARBOPEDIA', texto: 'Arbopedia' }
]

function tieneAprobacion(intervencion, verificaciones) {
    return verificaciones.some(
        (v) => v.intervencion.id === intervencion.id && v.resultado === 'APROBADA'
    )
}

// Lo que todavía impide certificar la demanda.
function pendientesDeCertificacion(intervenciones, verificaciones) {
    const vigentes = intervenciones.filter((i) => i.estado !== 'CANCELADA')

    if (vigentes.length === 0) {
        return ['La demanda no tiene intervenciones para certificar.']
    }

    const pendientes = []

    vigentes.forEach((i) => {
        const nombre = `#${i.id} ${textoTipo(i.tipoIntervencion)}`

        if (i.estado !== 'REALIZADA') {
            pendientes.push(`${nombre}: está ${textoEstado(i.estado).toLowerCase()}, falta realizarla.`)
        } else if (!tieneAprobacion(i, verificaciones)) {
            pendientes.push(`${nombre}: falta la verificación aprobada.`)
        }
    })

    return pendientes
}

function PanelVerificaciones({ intervenciones, verificaciones, esInspector, abierta, onCambio }) {
    const [intervencionId, setIntervencionId] = useState('')
    const [resultado, setResultado] = useState('APROBADA')
    const [evidencia, setEvidencia] = useState('')
    const [observaciones, setObservaciones] = useState('')

    const { ejecutar, error, enviando } = useAccion(() => {
        setIntervencionId('')
        setResultado('APROBADA')
        setEvidencia('')
        setObservaciones('')
        onCambio()
    })

    // Solo las realizadas que todavía no tienen una verificación aprobada.
    const porVerificar = intervenciones.filter(
        (i) => i.estado === 'REALIZADA' && !tieneAprobacion(i, verificaciones)
    )

    const registrar = (evento) => {
        evento.preventDefault()
        ejecutar(() => api.post('/api/verificaciones', {
            intervencion: { id: Number(intervencionId) },
            resultado,
            evidencia: evidencia.trim() || null,
            observaciones: observaciones.trim() || null
        }))
    }

    return (
        <div className="card mb-4">
            <div className="card-body">
                <h3 className="h5 mb-3">Verificación de intervenciones</h3>

                <div className="table-responsive">
                    <table className="table align-middle">
                        <thead>
                        <tr>
                            <th>Intervención</th>
                            <th>Fecha</th>
                            <th>Resultado</th>
                            <th>Responsable</th>
                            <th>Observaciones</th>
                        </tr>
                        </thead>
                        <tbody>
                        {verificaciones.length === 0 && (
                            <tr>
                                <td colSpan="5" className="text-secondary text-center py-3">
                                    Todavía no se registraron verificaciones.
                                </td>
                            </tr>
                        )}
                        {verificaciones.map((v) => (
                            <tr key={v.id}>
                                <td>#{v.intervencion.id} · {textoTipo(v.intervencion.tipoIntervencion)}</td>
                                <td>{formatearFecha(v.fecha)}</td>
                                <td><InsigniaEstado valor={v.resultado} /></td>
                                <td>{nombreCompleto(v.usuario)}</td>
                                <td>{v.observaciones || '—'}</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>

                {esInspector && abierta && porVerificar.length > 0 && (
                    <form onSubmit={registrar} className="row g-2 align-items-end">
                        <div className="col-md-4">
                            <label className="form-label">Intervención</label>
                            <select
                                className="form-select"
                                value={intervencionId}
                                onChange={(e) => setIntervencionId(e.target.value)}
                                required
                            >
                                <option value="" disabled>Seleccionar</option>
                                {porVerificar.map((i) => (
                                    <option key={i.id} value={i.id}>
                                        #{i.id} · {textoTipo(i.tipoIntervencion)} · Ejemplar #{i.ejemplar.id}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="col-md-3">
                            <label className="form-label">Resultado</label>
                            <select
                                className="form-select"
                                value={resultado}
                                onChange={(e) => setResultado(e.target.value)}
                                required
                            >
                                <option value="APROBADA">Aprobado</option>
                                <option value="NO_APROBADA">No aprobado</option>
                            </select>
                        </div>

                        <div className="col-md-5">
                            <label className="form-label">Evidencia (enlace, opcional)</label>
                            <input
                                type="url"
                                className="form-control"
                                value={evidencia}
                                maxLength={500}
                                placeholder="https://..."
                                onChange={(e) => setEvidencia(e.target.value)}
                            />
                        </div>

                        <div className="col-md-9">
                            <label className="form-label">Observaciones</label>
                            <input
                                className="form-control"
                                value={observaciones}
                                maxLength={1000}
                                onChange={(e) => setObservaciones(e.target.value)}
                                required={resultado === 'NO_APROBADA'}
                                placeholder={resultado === 'NO_APROBADA'
                                    ? 'Indicá qué hay que corregir'
                                    : ''}
                            />
                        </div>

                        <div className="col-md-3">
                            <button className="btn btn-outline-success w-100" disabled={enviando}>
                                Registrar verificación
                            </button>
                        </div>
                    </form>
                )}

                <Alerta>{error}</Alerta>
            </div>
        </div>
    )
}

function CorreccionOrden({ certificacion, onCambio }) {
    const [abierta, setAbierta] = useState(false)
    const [numero, setNumero] = useState('')

    const { ejecutar, error, enviando } = useAccion(() => {
        setAbierta(false)
        setNumero('')
        onCambio()
    })

    if (!abierta) {
        return (
            <button
                type="button"
                className="btn btn-sm btn-outline-secondary mt-3"
                onClick={() => setAbierta(true)}
            >
                Corregir número de orden
            </button>
        )
    }

    const corregir = (evento) => {
        evento.preventDefault()
        ejecutar(() => api.put(
            `/api/certificaciones/${encodeURIComponent(certificacion.id)}`,
            { numeroOrden: numero }
        ))
    }

    return (
        <form onSubmit={corregir} className="row g-2 align-items-end mt-2">
            <div className="col-md-5">
                <label className="form-label">Número de orden correcto</label>
                <input
                    className="form-control"
                    value={numero}
                    maxLength={100}
                    pattern="[A-Za-z0-9][A-Za-z0-9\-]*"
                    title="Solo letras, números y guiones"
                    onChange={(e) => setNumero(e.target.value.toUpperCase())}
                    required
                />
            </div>
            <div className="col-md-7 d-flex gap-2">
                <button className="btn btn-success" disabled={enviando}>
                    Guardar
                </button>
                <button
                    type="button"
                    className="btn btn-outline-secondary"
                    onClick={() => setAbierta(false)}
                >
                    Cancelar
                </button>
            </div>
            <div className="col-12">
                <Alerta>{error}</Alerta>
            </div>
        </form>
    )
}

function PanelCertificacion({
    demanda,
    certificacion,
    intervenciones,
    verificaciones,
    esAdministrativo,
    onCambio
}) {
    const [numero, setNumero] = useState('')
    const { ejecutar, error, enviando } = useAccion(onCambio)

    const pendientes = pendientesDeCertificacion(intervenciones, verificaciones)

    const certificar = (evento) => {
        evento.preventDefault()
        ejecutar(() => api.post('/api/certificaciones', {
            id: numero,
            demanda: { id: demanda.id }
        }))
    }

    let contenido

    if (certificacion) {
        contenido = (
            <>
                <dl className="row mb-0">
                    <dt className="col-sm-3">Orden de SAP</dt>
                    <dd className="col-sm-9">{certificacion.id}</dd>
                    <dt className="col-sm-3">Fecha</dt>
                    <dd className="col-sm-9">{formatearFecha(certificacion.fecha)}</dd>
                    <dt className="col-sm-3">Estado</dt>
                    <dd className="col-sm-9">
                        <span className="badge text-bg-success">Aprobada</span>
                    </dd>
                    <dt className="col-sm-3">Certificó</dt>
                    <dd className="col-sm-9">{nombreCompleto(certificacion.usuario)}</dd>
                </dl>

                {esAdministrativo && (
                    <CorreccionOrden certificacion={certificacion} onCambio={onCambio} />
                )}
            </>
        )
    } else if (demanda.estado === 'CANCELADA') {
        contenido = (
            <p className="text-secondary mb-0">
                La demanda fue cancelada, no genera certificación.
            </p>
        )
    } else if (demanda.estado !== 'EN_GESTION') {
        contenido = (
            <p className="text-secondary mb-0">
                La demanda todavía no tiene intervenciones en curso.
            </p>
        )
    } else {
        contenido = (
            <>
                {pendientes.length > 0 ? (
                    <div className="alert alert-warning py-2">
                        <div className="mb-1">Todavía no se puede certificar:</div>
                        <ul className="mb-0">
                            {pendientes.map((texto) => <li key={texto}>{texto}</li>)}
                        </ul>
                    </div>
                ) : (
                    <div className="alert alert-success py-2">
                        Todas las intervenciones están realizadas y aprobadas.
                    </div>
                )}

                {esAdministrativo ? (
                    <form onSubmit={certificar} className="row g-2 align-items-end">
                        <div className="col-md-5">
                            <label className="form-label">Número de orden de SAP</label>
                            <input
                                className="form-control"
                                value={numero}
                                maxLength={100}
                                pattern="[A-Za-z0-9][A-Za-z0-9\-]*"
                                title="Solo letras, números y guiones"
                                onChange={(e) => setNumero(e.target.value.toUpperCase())}
                                disabled={pendientes.length > 0}
                                required
                            />
                        </div>

                        <div className="col-md-4">
                            <button
                                className="btn btn-success"
                                disabled={enviando || pendientes.length > 0}
                            >
                                Certificar demanda
                            </button>
                        </div>
                    </form>
                ) : (
                    <p className="text-secondary mb-0">
                        La certificación la registra el personal administrativo con el
                        número de orden enviado desde SAP.
                    </p>
                )}
            </>
        )
    }

    return (
        <div className="card mb-4">
            <div className="card-body">
                <h3 className="h5 mb-3">Certificación de demanda</h3>
                {contenido}
                <Alerta>{error}</Alerta>
            </div>
        </div>
    )
}

function PanelDerivaciones({ demanda, certificacion, derivaciones, esAdministrativo, onCambio }) {
    const [sistema, setSistema] = useState('')

    const { ejecutar, error, enviando } = useAccion(() => {
        setSistema('')
        onCambio()
    })

    const derivados = new Set(derivaciones.map((d) => d.sistemaDestino))
    const disponibles = SISTEMAS.filter((s) => !derivados.has(s.valor))
    const certificada = demanda.estado === 'CERTIFICADA' && certificacion?.estado === 'APROBADA'

    const derivar = (evento) => {
        evento.preventDefault()
        ejecutar(() => api.post('/api/derivaciones', {
            demanda: { id: demanda.id },
            sistemaDestino: sistema
        }))
    }

    const nombreSistema = (valor) =>
        SISTEMAS.find((s) => s.valor === valor)?.texto ?? valor

    let formulario = null

    if (esAdministrativo) {
        if (!certificada) {
            formulario = (
                <p className="text-secondary mb-0">
                    Se puede derivar cuando la certificación de la demanda está aprobada.
                </p>
            )
        } else if (disponibles.length === 0) {
            formulario = (
                <p className="text-secondary mb-0">
                    La demanda ya fue derivada a todos los sistemas.
                </p>
            )
        } else {
            formulario = (
                <form onSubmit={derivar} className="row g-2 align-items-end">
                    <div className="col-md-4">
                        <label className="form-label">Sistema de destino</label>
                        <select
                            className="form-select"
                            value={sistema}
                            onChange={(e) => setSistema(e.target.value)}
                            required
                        >
                            <option value="" disabled>Seleccionar</option>
                            {disponibles.map((s) => (
                                <option key={s.valor} value={s.valor}>{s.texto}</option>
                            ))}
                        </select>
                    </div>

                    <div className="col-md-3">
                        <button className="btn btn-outline-success w-100" disabled={enviando}>
                            Derivar
                        </button>
                    </div>
                </form>
            )
        }
    }

    return (
        <div className="card mb-4">
            <div className="card-body">
                <h3 className="h5 mb-3">Derivaciones a sistemas externos</h3>

                <div className="table-responsive">
                    <table className="table align-middle">
                        <thead>
                        <tr>
                            <th>Sistema</th>
                            <th>Fecha</th>
                            <th>Estado</th>
                            <th>Derivó</th>
                        </tr>
                        </thead>
                        <tbody>
                        {derivaciones.length === 0 && (
                            <tr>
                                <td colSpan="4" className="text-secondary text-center py-3">
                                    No hay derivaciones registradas.
                                </td>
                            </tr>
                        )}
                        {derivaciones.map((d) => (
                            <tr key={d.id}>
                                <td>{nombreSistema(d.sistemaDestino)}</td>
                                <td>{formatearFecha(d.fecha)}</td>
                                <td><InsigniaEstado valor="DERIVADO" /></td>
                                <td>{nombreCompleto(d.usuario)}</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>

                {formulario}

                <Alerta>{error}</Alerta>
            </div>
        </div>
    )
}

export { PanelVerificaciones, PanelCertificacion, PanelDerivaciones }
