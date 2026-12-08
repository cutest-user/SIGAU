import { api } from '../../api/cliente'
import {
    DIAGNOSTICOS,
    fechaDeHoy,
    formatearFecha,
    listaDeEspecies,
    nombreCompleto,
    textoEstado,
    textoUbicacion
} from '../../api/formatos'
import useAuth from '../../auth/useAuth'
import Alerta from '../../components/Alerta'
import Cargando from '../../components/Cargando'
import useAccion from '../../hooks/useAccion'
import useDatos from '../../hooks/useDatos'
import { useCallback, useId, useState } from 'react'

function Evidencias({ inspeccion, esInspector, onCerrar }) {
    const cargar = useCallback(
        () => api.get(`/api/evidencias-inspeccion/inspeccion/${inspeccion.id}`),
        [inspeccion.id]
    )
    const { datos, error, cargando, recargar } = useDatos(cargar)
    const [url, setUrl] = useState('')
    const [descripcion, setDescripcion] = useState('')

    const accion = useAccion(() => {
        setUrl('')
        setDescripcion('')
        recargar()
    })

    const agregar = (evento) => {
        evento.preventDefault()
        accion.ejecutar(() => api.post('/api/evidencias-inspeccion', {
            inspeccionId: inspeccion.id,
            url,
            descripcion: descripcion || null
        }))
    }

    return (
        <div className="card mb-4">
            <div className="card-body">
                <div className="d-flex justify-content-between align-items-center mb-3">
                    <h3 className="h5 mb-0">Evidencias de la inspección #{inspeccion.id}</h3>
                    <button className="btn btn-sm btn-outline-secondary" onClick={onCerrar}>
                        Cerrar
                    </button>
                </div>

                <Alerta>{error}</Alerta>
                {cargando && <Cargando />}

                {datos && datos.length === 0 && (
                    <p className="text-secondary">No hay evidencias cargadas.</p>
                )}

                {datos && datos.length > 0 && (
                    <ul>
                        {datos.map((evidencia) => (
                            <li key={evidencia.id}>
                                <a href={evidencia.url} target="_blank" rel="noreferrer">
                                    {evidencia.descripcion || evidencia.url}
                                </a>{' '}
                                <span className="text-secondary small">
                                    {formatearFecha(evidencia.fecha)}
                                </span>
                            </li>
                        ))}
                    </ul>
                )}

                {esInspector && (
                    <form onSubmit={agregar} className="row g-2 align-items-end">
                        <div className="col-md-6">
                            <label className="form-label">Enlace a la fotografía o archivo</label>
                            <input
                                type="url"
                                className="form-control"
                                placeholder="https://..."
                                value={url}
                                maxLength={500}
                                onChange={(e) => setUrl(e.target.value)}
                                required
                            />
                        </div>
                        <div className="col-md-4">
                            <label className="form-label">Descripción</label>
                            <input
                                className="form-control"
                                value={descripcion}
                                maxLength={255}
                                onChange={(e) => setDescripcion(e.target.value)}
                            />
                        </div>
                        <div className="col-md-2">
                            <button className="btn btn-outline-success w-100" disabled={accion.enviando}>
                                Agregar
                            </button>
                        </div>
                    </form>
                )}

                <Alerta>{accion.error}</Alerta>
            </div>
        </div>
    )
}

function FormularioInspeccion({ ejemplares, inspeccion, onGuardada, onCancelar }) {
    const idEspecies = useId()
    const [ejemplarId, setEjemplarId] = useState(inspeccion ? String(inspeccion.ejemplar.id) : '')
    const [fecha, setFecha] = useState(inspeccion?.fecha ?? fechaDeHoy())
    const [especie, setEspecie] = useState(inspeccion?.especieIdentificada ?? '')
    const [altura, setAltura] = useState(inspeccion?.altura ?? '')
    const [dap, setDap] = useState(inspeccion?.dap ?? '')
    const [diagnostico, setDiagnostico] = useState(inspeccion?.diagnostico ?? '')
    const [observaciones, setObservaciones] = useState(inspeccion?.observaciones ?? '')

    const especies = listaDeEspecies(ejemplares)

    // Solo se inspeccionan árboles en pie; al editar se mantiene el elegido.
    const seleccionables = ejemplares
        .filter((e) => e.estado === 'ACTIVO' || String(e.id) === ejemplarId)
        .sort((a, b) => textoUbicacion(a.ubicacion).localeCompare(textoUbicacion(b.ubicacion), 'es'))

    const ejemplarSeleccionado = ejemplares.find(
        (e) => String(e.id) === ejemplarId
    )

    const autocompletar = () => {
        if (!ejemplarSeleccionado) return

        setEspecie(ejemplarSeleccionado.especie || '')
        setAltura(ejemplarSeleccionado.altura ?? '')
        setDap(ejemplarSeleccionado.dap ?? '')
    }

    // Un diagnóstico cargado antes de existir la lista se sigue mostrando.
    const opcionesDiagnostico = diagnostico && !DIAGNOSTICOS.includes(diagnostico)
        ? [diagnostico, ...DIAGNOSTICOS]
        : DIAGNOSTICOS

    const accion = useAccion(onGuardada)

    const enviar = (evento) => {
        evento.preventDefault()

        const datos = {
            ejemplar: { id: Number(ejemplarId) },
            fecha: fecha || null,
            especieIdentificada: especie.trim() || null,
            altura: altura === '' ? null : Number(altura),
            dap: dap === '' ? null : Number(dap),
            diagnostico,
            observaciones: observaciones.trim() || null
        }

        accion.ejecutar(() => {
            if (inspeccion) {
                return api.put(`/api/inspecciones/${inspeccion.id}`, datos)
            }

            return api.post('/api/inspecciones', datos)
        })
    }

    return (
        <div className="card mb-4">
            <div className="card-body">
                <h3 className="h5 mb-3">
                    {inspeccion ? `Editar inspección #${inspeccion.id}` : 'Nueva inspección'}
                </h3>

                <form onSubmit={enviar}>
                    <div className="row g-3">
                        <div className="col-md-8">
                            <label className="form-label">Ejemplar</label>
                            <select
                                className="form-select"
                                value={ejemplarId}
                                onChange={(e) => setEjemplarId(e.target.value)}
                                disabled={Boolean(inspeccion)}
                                required
                            >
                                <option value="" disabled>Seleccionar ejemplar</option>
                                {seleccionables.map((e) => (
                                    <option key={e.id} value={e.id}>
                                        {textoUbicacion(e.ubicacion)} · #{e.id} · {e.especie || 'Sin identificar'}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="col-md-4">
                            <label className="form-label">Fecha</label>
                            <input
                                type="date"
                                className="form-control"
                                value={fecha}
                                max={fechaDeHoy()}
                                onChange={(e) => setFecha(e.target.value)}
                                required
                            />
                        </div>

                        {ejemplarSeleccionado && (
                            <div className="col-12">
                                <div className="card bg-light">
                                    <div className="card-body">
                                        <h4 className="h6 mb-3">
                                            Datos registrados del ejemplar #{ejemplarSeleccionado.id}
                                        </h4>

                                        <div className="row g-2">
                                            <div className="col-md-4">
                                                <strong>Especie:</strong>{' '}
                                                {ejemplarSeleccionado.especie || 'Sin identificar'}
                                            </div>

                                            <div className="col-md-4">
                                                <strong>Estado:</strong>{' '}
                                                {textoEstado(ejemplarSeleccionado.estado)}
                                            </div>

                                            <div className="col-md-4">
                                                <strong>Ubicación:</strong>{' '}
                                                {textoUbicacion(ejemplarSeleccionado.ubicacion)}
                                            </div>

                                            <div className="col-md-4">
                                                <strong>Altura:</strong>{' '}
                                                {ejemplarSeleccionado.altura != null
                                                    ? `${ejemplarSeleccionado.altura} m`
                                                    : 'Sin registrar'}
                                            </div>

                                            <div className="col-md-4">
                                                <strong>DAP:</strong>{' '}
                                                {ejemplarSeleccionado.dap != null
                                                    ? `${ejemplarSeleccionado.dap} cm`
                                                    : 'Sin registrar'}
                                            </div>

                                            <div className="col-12">
                                                <strong>Observaciones:</strong>{' '}
                                                {ejemplarSeleccionado.observaciones || 'Sin observaciones'}
                                            </div>
                                        </div>

                                        <button
                                            type="button"
                                            className="btn btn-sm btn-outline-success mt-3"
                                            onClick={autocompletar}
                                        >
                                            Autocompletar especie, altura y DAP
                                        </button>

                                        <div className="text-secondary small mt-2">
                                            Si la especie, la altura o el DAP que cargás son distintos a los
                                            registrados, el ejemplar se actualiza y el cambio queda en su historial.
                                        </div>
                                    </div>
                                </div>
                            </div>
                        )}

                        <div className="col-md-6">
                            <label className="form-label">Especie identificada</label>
                            <input
                                className="form-control"
                                value={especie}
                                maxLength={100}
                                list={idEspecies}
                                autoComplete="off"
                                onChange={(e) => setEspecie(e.target.value)}
                            />
                            <datalist id={idEspecies}>
                                {especies.map((nombre) => (
                                    <option key={nombre} value={nombre} />
                                ))}
                            </datalist>
                        </div>

                        <div className="col-6 col-md-3">
                            <label className="form-label">Altura (m)</label>
                            <input
                                type="number"
                                min="0"
                                max="60"
                                step="0.01"
                                className="form-control"
                                value={altura}
                                onChange={(e) => setAltura(e.target.value)}
                            />
                        </div>

                        <div className="col-6 col-md-3">
                            <label className="form-label">DAP (cm)</label>
                            <input
                                type="number"
                                min="0"
                                max="500"
                                step="0.01"
                                className="form-control"
                                value={dap}
                                onChange={(e) => setDap(e.target.value)}
                            />
                        </div>

                        <div className="col-md-6">
                            <label className="form-label">Diagnóstico</label>
                            <select
                                className="form-select"
                                value={diagnostico}
                                onChange={(e) => setDiagnostico(e.target.value)}
                                required
                            >
                                <option value="" disabled>Seleccionar diagnóstico</option>
                                {opcionesDiagnostico.map((opcion) => (
                                    <option key={opcion} value={opcion}>{opcion}</option>
                                ))}
                            </select>
                        </div>

                        <div className="col-12">
                            <label className="form-label">Observaciones</label>
                            <textarea
                                className="form-control"
                                rows="2"
                                maxLength={2000}
                                value={observaciones}
                                onChange={(e) => setObservaciones(e.target.value)}
                                required={diagnostico.startsWith('Otro')}
                            />
                        </div>
                    </div>

                    <Alerta>{accion.error}</Alerta>

                    <div className="d-flex gap-2 mt-3">
                        <button className="btn btn-success" disabled={accion.enviando}>
                            {accion.enviando ? 'Guardando...' : 'Guardar inspección'}
                        </button>
                        <button className="btn btn-outline-secondary" type="button" onClick={onCancelar}>
                            Cancelar
                        </button>
                    </div>
                </form>
            </div>
        </div>
    )
}

function PantallaInspecciones() {
    const { usuario, esInspector } = useAuth()
    const cargar = useCallback(async () => {
        const [inspecciones, ejemplares] = await Promise.all([
            api.get('/api/inspecciones'),
            api.get('/api/ejemplares')
        ])
        return { inspecciones, ejemplares }
    }, [])
    const { datos, error, cargando, recargar } = useDatos(cargar)
    const [mostrandoForm, setMostrandoForm] = useState(false)
    const [seleccionada, setSeleccionada] = useState(null)

    const [editando, setEditando] = useState(null)
    const [inspectorFiltro, setInspectorFiltro] = useState('')
    const [diagnosticoFiltro, setDiagnosticoFiltro] = useState('')

    const inspecciones = [...(datos?.inspecciones ?? [])]
        .sort((a, b) => b.id - a.id)

    const inspectores = [...new Map(
        inspecciones
            .filter((i) => i.inspector)
            .map((i) => [i.inspector.id, i.inspector])
    ).values()].sort((a, b) =>
        nombreCompleto(a).localeCompare(nombreCompleto(b), 'es')
    )

    const inspeccionesFiltradas = inspecciones.filter((i) => {
        const coincideInspector =
            !inspectorFiltro || String(i.inspector?.id) === inspectorFiltro

        const coincideDiagnostico =
            (i.diagnostico || '')
                .toLowerCase()
                .includes(diagnosticoFiltro.trim().toLowerCase())

        return coincideInspector && coincideDiagnostico
    })

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
                <div>
                    <h2 className="h3 mb-1">Inspecciones</h2>
                    <p className="text-secondary mb-0">
                        Evaluaciones técnicas realizadas sobre los ejemplares.
                    </p>
                </div>

                {esInspector && !mostrandoForm && !editando && (
                    <button className="btn btn-success" onClick={() => setMostrandoForm(true)}>
                        + Nueva inspección
                    </button>
                )}
            </div>

            <Alerta>{error}</Alerta>

            {esInspector && (mostrandoForm || editando) && datos && (
                <FormularioInspeccion
                    key={editando?.id ?? 'nueva'}
                    ejemplares={datos.ejemplares}
                    inspeccion={editando}
                    onCancelar={() => {
                        setMostrandoForm(false)
                        setEditando(null)
                    }}
                    onGuardada={() => {
                        setMostrandoForm(false)
                        setEditando(null)
                        recargar()
                    }}
                />
            )}

            {seleccionada && (
                <Evidencias
                    inspeccion={seleccionada}
                    esInspector={esInspector}
                    onCerrar={() => setSeleccionada(null)}
                />
            )}

            <div className="card">
                <div className="card-body">
                    {!cargando && (
                        <div className="row g-3 mb-3">
                            <div className="col-md-5">
                                <label className="form-label">Filtrar por inspector</label>
                                <select
                                    className="form-select"
                                    value={inspectorFiltro}
                                    onChange={(e) => setInspectorFiltro(e.target.value)}
                                >
                                    <option value="">Todos los inspectores</option>
                                    {inspectores.map((inspector) => (
                                        <option key={inspector.id} value={inspector.id}>
                                            {nombreCompleto(inspector)}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="col-md-7">
                                <label className="form-label">Buscar por diagnóstico</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    placeholder="Escribir diagnóstico..."
                                    value={diagnosticoFiltro}
                                    onChange={(e) => setDiagnosticoFiltro(e.target.value)}
                                />
                            </div>
                        </div>
                    )}
                    {cargando ? (
                        <Cargando />
                    ) : (
                        <div className="table-responsive">
                            <table className="table table-hover align-middle">
                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Fecha</th>
                                    <th>Ejemplar</th>
                                    <th>Inspector</th>
                                    <th>Diagnóstico</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                {inspeccionesFiltradas.length === 0 && (
                                    <tr>
                                        <td colSpan="6" className="text-center text-secondary py-4">
                                            No se encontraron inspecciones con los filtros seleccionados.
                                        </td>
                                    </tr>
                                )}

                                {inspeccionesFiltradas.map((i) => (
                                    <tr key={i.id}>
                                        <td>{i.id}</td>
                                        <td>{formatearFecha(i.fecha)}</td>
                                        <td>
                                            #{i.ejemplar.id} · {i.especieIdentificada || i.ejemplar.especie || 'Sin identificar'}
                                        </td>
                                        <td>{nombreCompleto(i.inspector)}</td>
                                        <td>{i.diagnostico || '—'}</td>
                                        <td className="text-end">
                                            {esInspector && i.inspector?.id === usuario?.id && (
                                                <button
                                                    className="btn btn-sm btn-outline-primary me-2"
                                                    onClick={() => {
                                                        setMostrandoForm(false)
                                                        setSeleccionada(null)
                                                        setEditando(i)
                                                    }}
                                                >
                                                    Editar
                                                </button>
                                            )}

                                            <button
                                                className="btn btn-sm btn-outline-success"
                                                onClick={() => setSeleccionada(i)}
                                            >
                                                Evidencias
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        </div>
    )
}

export default PantallaInspecciones
