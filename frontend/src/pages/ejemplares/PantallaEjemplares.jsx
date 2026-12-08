import { useCallback, useId, useState } from 'react'
import { api, mensajeDeError } from '../../api/cliente'
import {
    formatearFecha,
    listaDeEspecies,
    nombreCompleto,
    textoEstado,
    textoTipo,
    textoUbicacion
} from '../../api/formatos'
import {
    guardarUbicacion,
    sinTildes,
    UBICACION_VACIA,
    ubicacionParaFormulario
} from '../../api/ubicaciones'
import Alerta from '../../components/Alerta'
import CamposUbicacion from '../../components/CamposUbicacion'
import Cargando from '../../components/Cargando'
import InsigniaEstado from '../../components/InsigniaEstado'
import LineaHistorial from '../../components/LineaHistorial'
import useDatos from '../../hooks/useDatos'
import useAuth from '../../auth/useAuth'

function numeroONulo(valor) {
    return valor === '' || valor === null ? null : Number(valor)
}

function CampoEspecie({ valor, onChange, especies }) {
    const idLista = useId()

    return (
        <>
            <label className="form-label">Especie</label>
            <input
                className="form-control"
                value={valor}
                maxLength={100}
                list={idLista}
                onChange={(e) => onChange(e.target.value)}
                onBlur={() => onChange(valor.trim().replace(/\s+/g, ' '))}
                placeholder="Especie identificada"
                autoComplete="off"
                required
            />
            <datalist id={idLista}>
                {especies.map((especie) => (
                    <option key={especie} value={especie} />
                ))}
            </datalist>
        </>
    )
}

function HistorialEjemplar({ ejemplar, onCerrar }) {
    const cargar = useCallback(
        () => api.get(`/api/seguimiento/ejemplar/${ejemplar.id}/historial`),
        [ejemplar.id]
    )
    const { datos, error, cargando } = useDatos(cargar)

    return (
        <div className="card mb-4">
            <div className="card-body">
                <div className="d-flex justify-content-between align-items-center mb-3">
                    <h3 className="h5 mb-0">
                        Historial del ejemplar #{ejemplar.id}
                        <span className="text-secondary fw-normal">
                            {' '}· {ejemplar.especie || 'Sin identificar'} · {textoUbicacion(ejemplar.ubicacion)}
                        </span>
                    </h3>
                    <button className="btn btn-sm btn-outline-secondary" onClick={onCerrar}>
                        Cerrar
                    </button>
                </div>

                <Alerta>{error}</Alerta>
                {cargando && <Cargando />}

                {datos && (
                    <div className="row g-4">
                        <div className="col-md-6">
                            <h4 className="h6">Demandas</h4>
                            {datos.demandas.length === 0 && (
                                <p className="text-secondary">Sin demandas asociadas.</p>
                            )}
                            <ul>
                                {datos.demandas.map((d) => (
                                    <li key={d.demanda.id}>
                                        #{d.demanda.id} · {textoEstado(d.demanda.motivo)}{' '}
                                        <InsigniaEstado valor={d.demanda.estado} />
                                    </li>
                                ))}
                            </ul>

                            <h4 className="h6">Inspecciones</h4>
                            {datos.inspecciones.length === 0 && (
                                <p className="text-secondary">Sin inspecciones.</p>
                            )}
                            <ul>
                                {datos.inspecciones.map((i) => (
                                    <li key={i.id}>
                                        {formatearFecha(i.fecha)} · {i.diagnostico || 'Sin diagnóstico'}
                                        {i.especieIdentificada && ` · ${i.especieIdentificada}`}
                                        <span className="text-secondary small">
                                            {' '}({nombreCompleto(i.inspector)})
                                        </span>
                                    </li>
                                ))}
                            </ul>

                            <h4 className="h6">Intervenciones</h4>
                            {datos.intervenciones.length === 0 && (
                                <p className="text-secondary">Sin intervenciones.</p>
                            )}
                            <ul>
                                {datos.intervenciones.map((i) => (
                                    <li key={i.id}>
                                        #{i.id} · {textoTipo(i.tipoIntervencion)}{' '}
                                        <InsigniaEstado valor={i.estado} />
                                    </li>
                                ))}
                            </ul>
                        </div>

                        <div className="col-md-6">
                            <h4 className="h6">Cambios registrados</h4>
                            <LineaHistorial cambios={datos.cambios} />
                        </div>
                    </div>
                )}
            </div>
        </div>
    )
}

function FormularioEjemplar({ especies, onGuardado, onCancelar }) {
    const [especie, setEspecie] = useState('')
    const [altura, setAltura] = useState('')
    const [dap, setDap] = useState('')
    const [observaciones, setObservaciones] = useState('')
    const [ubicacion, setUbicacion] = useState(UBICACION_VACIA)
    const [ubicacionGuardada, setUbicacionGuardada] = useState(null)
    const [existentes, setExistentes] = useState([])
    const [error, setError] = useState('')
    const [enviando, setEnviando] = useState(false)

    const cambiarUbicacion = (valor) => {
        setUbicacion(valor)
        setUbicacionGuardada(null)
        setExistentes([])
    }

    const datosEjemplar = (lugar) => ({
        especie: especie.trim(),
        altura: numeroONulo(altura),
        dap: numeroONulo(dap),
        ubicacion: lugar,
        observaciones: observaciones.trim() || null
    })

    const guardar = async (confirmado) => {
        setError('')
        setEnviando(true)

        try {
            const lugar = ubicacionGuardada ?? await guardarUbicacion(ubicacion)
            setUbicacionGuardada(lugar)

            if (!confirmado) {
                const cercanos = await api.get(`/api/ejemplares?ubicacionId=${lugar.id}`)

                if (cercanos.length > 0) {
                    setExistentes(cercanos)
                    setEnviando(false)
                    return
                }
            }

            await api.post('/api/ejemplares', datosEjemplar({ id: lugar.id }))

            onGuardado()
        } catch (fallo) {
            setError(mensajeDeError(fallo))
            setEnviando(false)
        }
    }

    // El árbol ya estaba registrado en la dirección: se actualiza ese
    // ejemplar y el cambio queda en su historial (por ejemplo, una reposición
    // con otra especie después de una extracción).
    const actualizarExistente = async (existente) => {
        setError('')
        setEnviando(true)

        try {
            await api.put(`/api/ejemplares/${existente.id}`, {
                ...datosEjemplar(existente.ubicacion),
                observaciones: observaciones.trim() || existente.observaciones || null
            })

            onGuardado()
        } catch (fallo) {
            setError(mensajeDeError(fallo))
            setEnviando(false)
        }
    }

    return (
        <div className="card mb-4">
            <div className="card-body">
                <h3 className="h5 mb-3">Nuevo ejemplar</h3>

                <Alerta>{error}</Alerta>

                {existentes.length > 0 && (
                    <div className="alert alert-warning">
                        <p className="mb-2">
                            Ya hay ejemplares registrados en {textoUbicacion(ubicacionGuardada)}.
                            Si es el mismo lugar, actualizá ese ejemplar para conservar su historial.
                        </p>
                        <ul className="list-unstyled mb-3">
                            {existentes.map((e) => (
                                <li key={e.id} className="d-flex flex-wrap align-items-center gap-2 mb-2">
                                    <span>
                                        #{e.id} · {e.especie || 'Sin identificar'}{' '}
                                        <InsigniaEstado valor={e.estado} />
                                    </span>
                                    <button
                                        className="btn btn-outline-dark btn-sm"
                                        type="button"
                                        disabled={enviando}
                                        onClick={() => actualizarExistente(e)}
                                    >
                                        {e.estado === 'EXTRAIDO'
                                            ? `Registrar reposición en #${e.id}`
                                            : `Actualizar #${e.id} con estos datos`}
                                    </button>
                                </li>
                            ))}
                        </ul>
                        <button
                            className="btn btn-warning btn-sm"
                            type="button"
                            disabled={enviando}
                            onClick={() => guardar(true)}
                        >
                            Es otro árbol, registrar igual
                        </button>
                    </div>
                )}

                <form onSubmit={(e) => { e.preventDefault(); guardar(false) }}>
                    <div className="row g-3">
                        <div className="col-md-4">
                            <CampoEspecie valor={especie} onChange={setEspecie} especies={especies} />
                        </div>

                        <div className="col-6 col-md-4">
                            <label className="form-label">Altura del árbol (m)</label>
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

                        <div className="col-6 col-md-4">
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

                        <CamposUbicacion valor={ubicacion} onChange={cambiarUbicacion} />

                        <div className="col-12">
                            <label className="form-label">Observaciones</label>
                            <input
                                className="form-control"
                                value={observaciones}
                                maxLength={1000}
                                onChange={(e) => setObservaciones(e.target.value)}
                            />
                        </div>
                    </div>

                    <div className="d-flex gap-2 mt-3">
                        <button className="btn btn-success" disabled={enviando}>
                            {enviando ? 'Guardando...' : 'Guardar ejemplar'}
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

function FormularioEdicionEjemplar({ ejemplar, especies, onGuardado, onCancelar }) {
    const [especie, setEspecie] = useState(ejemplar.especie || '')
    const [altura, setAltura] = useState(ejemplar.altura ?? '')
    const [dap, setDap] = useState(ejemplar.dap ?? '')
    const [observaciones, setObservaciones] = useState(
        ejemplar.observaciones || ''
    )
    const [ubicacion, setUbicacion] = useState(ubicacionParaFormulario(ejemplar.ubicacion))
    const [error, setError] = useState('')
    const [enviando, setEnviando] = useState(false)

    const extraido = ejemplar.estado === 'EXTRAIDO'

    const guardar = async (evento) => {
        evento.preventDefault()
        setError('')
        setEnviando(true)

        try {
            await api.put(`/api/ejemplares/${ejemplar.id}`, {
                especie: especie.trim(),
                altura: numeroONulo(altura),
                dap: numeroONulo(dap),
                observaciones: observaciones.trim() || null,
                ubicacion: {
                    id: ejemplar.ubicacion.id,
                    ...ubicacion
                }
            })

            onGuardado()
        } catch (err) {
            setError(mensajeDeError(err))
        } finally {
            setEnviando(false)
        }
    }

    return (
        <div className="card mb-4">
            <div className="card-header">
                <strong>Editar ejemplar #{ejemplar.id}</strong>
            </div>

            <form onSubmit={guardar}>
                <div className="card-body">
                    {error && <Alerta tipo="danger">{error}</Alerta>}

                    {extraido && (
                        <div className="alert alert-info py-2">
                            Este ejemplar fue extraído. Si se plantó otro árbol en el mismo lugar,
                            cargá la nueva especie: queda registrado como reposición y el ejemplar
                            vuelve a estar activo, con todo su historial.
                        </div>
                    )}

                    <div className="row g-3">
                        <div className="col-md-6">
                            <CampoEspecie valor={especie} onChange={setEspecie} especies={especies} />
                        </div>

                        <div className="col-md-3">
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

                        <div className="col-md-3">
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

                        <CamposUbicacion
                            valor={ubicacion}
                            onChange={setUbicacion}
                        />

                        <div className="col-12">
                            <label className="form-label">Observaciones</label>
                            <textarea
                                className="form-control"
                                rows="3"
                                maxLength={1000}
                                value={observaciones}
                                onChange={(e) => setObservaciones(e.target.value)}
                            />
                        </div>

                        <div className="col-12 text-secondary small">
                            Cada cambio queda registrado en el historial del ejemplar.
                        </div>
                    </div>
                </div>

                <div className="card-footer d-flex gap-2">
                    <button
                        type="submit"
                        className="btn btn-primary"
                        disabled={enviando}
                    >
                        {enviando ? 'Guardando...' : 'Guardar cambios'}
                    </button>

                    <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={onCancelar}
                        disabled={enviando}
                    >
                        Cancelar
                    </button>
                </div>
            </form>
        </div>
    )
}

function PantallaEjemplares() {
    const { esInspector } = useAuth()
    const cargar = useCallback(() => api.get('/api/ejemplares'), [])
    const { datos, error, cargando, recargar } = useDatos(cargar)
    const [mostrandoForm, setMostrandoForm] = useState(false)
    const [seleccionado, setSeleccionado] = useState(null)
    const [busqueda, setBusqueda] = useState('')
    const [editando, setEditando] = useState(null)

    const especies = listaDeEspecies(datos ?? [])

    const texto = sinTildes(busqueda.trim())
    const ejemplares = (datos ?? [])
        .filter((e) => !texto
            || sinTildes(e.especie ?? '').includes(texto)
            || sinTildes(textoUbicacion(e.ubicacion)).includes(texto))
        .sort((a, b) => b.id - a.id)

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
                <div>
                    <h2 className="h3 mb-1">Ejemplares</h2>
                    <p className="text-secondary mb-0">
                        Árboles registrados y su historial de intervenciones.
                    </p>
                </div>

                {esInspector && !mostrandoForm && (
                    <button
                        className="btn btn-success"
                        onClick={() => {
                            setEditando(null)
                            setMostrandoForm(true)
                        }}
                    >
                        + Nuevo ejemplar
                    </button>
                )}
            </div>

            {esInspector && mostrandoForm && (
                <FormularioEjemplar
                    especies={especies}
                    onCancelar={() => setMostrandoForm(false)}
                    onGuardado={() => {
                        setMostrandoForm(false)
                        recargar()
                    }}
                />
            )}

            {esInspector && editando && (
                <FormularioEdicionEjemplar
                    key={editando.id}
                    ejemplar={editando}
                    especies={especies}
                    onGuardado={() => {
                        setEditando(null)
                        recargar()
                    }}
                    onCancelar={() => setEditando(null)}
                />
            )}

            {seleccionado && (
                <HistorialEjemplar
                    key={seleccionado.id}
                    ejemplar={seleccionado}
                    onCerrar={() => setSeleccionado(null)}
                />
            )}

            <Alerta>{error}</Alerta>

            <div className="card">
                <div className="card-body">
                    <div className="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
                        <h3 className="h5 mb-0">Listado de ejemplares</h3>
                        <input
                            className="form-control w-auto"
                            placeholder="Buscar por especie o calle"
                            value={busqueda}
                            onChange={(e) => setBusqueda(e.target.value)}
                        />
                    </div>

                    {cargando ? (
                        <Cargando />
                    ) : (
                        <div className="table-responsive">
                            <table className="table table-hover align-middle">
                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Especie</th>
                                    <th>Ubicación</th>
                                    <th>Altura</th>
                                    <th>DAP</th>
                                    <th>Estado</th>
                                    <th>Alta</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                {ejemplares.length === 0 && (
                                    <tr>
                                        <td colSpan="8" className="text-center text-secondary py-4">
                                            No hay ejemplares para mostrar.
                                        </td>
                                    </tr>
                                )}
                                {ejemplares.map((e) => (
                                    <tr key={e.id}>
                                        <td>{e.id}</td>
                                        <td>{e.especie || 'Sin identificar'}</td>
                                        <td>{textoUbicacion(e.ubicacion)}</td>
                                        <td>{e.altura != null ? `${e.altura} m` : '—'}</td>
                                        <td>{e.dap != null ? `${e.dap} cm` : '—'}</td>
                                        <td><InsigniaEstado valor={e.estado} /></td>
                                        <td>{formatearFecha(e.fechaAlta)}</td>
                                        <td className="text-end text-nowrap">
                                            {esInspector && (
                                                <button
                                                    className="btn btn-sm btn-outline-primary me-2"
                                                    onClick={() => {
                                                        setMostrandoForm(false)
                                                        setSeleccionado(null)
                                                        setEditando(e)
                                                    }}
                                                >
                                                    Editar
                                                </button>
                                            )}
                                            <button
                                                className="btn btn-sm btn-outline-success"
                                                onClick={() => setSeleccionado(e)}
                                            >
                                                Historial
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

export default PantallaEjemplares
