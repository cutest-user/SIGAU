import { useCallback, useState } from 'react'
import { api } from '../../api/cliente'
import { ROLES, textoRol } from '../../api/formatos'
import useAuth from '../../auth/useAuth'
import Alerta from '../../components/Alerta'
import Cargando from '../../components/Cargando'
import useAccion from '../../hooks/useAccion'
import useDatos from '../../hooks/useDatos'

const FORMULARIO_VACIO = { nombre: '', apellido: '', email: '', password: '', rolId: '1' }

function FormularioUsuario({ usuario, esPropio, onGuardado, onCancelar }) {
    const editando = Boolean(usuario)
    const [valores, setValores] = useState(
        editando
            ? {
                nombre: usuario.nombre,
                apellido: usuario.apellido,
                email: usuario.email,
                password: '',
                rolId: String(usuario.rolId)
            }
            : FORMULARIO_VACIO
    )
    const accion = useAccion(onGuardado)

    const cambiar = (campo) => (evento) =>
        setValores({ ...valores, [campo]: evento.target.value })

    const enviar = (evento) => {
        evento.preventDefault()

        const datos = {
            nombre: valores.nombre.trim(),
            apellido: valores.apellido.trim(),
            email: valores.email.trim(),
            password: valores.password || null,
            rolId: Number(valores.rolId),
            activo: editando ? usuario.activo : true
        }

        accion.ejecutar(() => editando
            ? api.put(`/api/usuarios/${usuario.id}`, datos)
            : api.post('/api/usuarios', datos))
    }

    return (
        <form onSubmit={enviar} className="card mb-4">
            <div className="card-body">
                <h3 className="h5 mb-3">
                    {editando ? `Modificar a ${usuario.nombre} ${usuario.apellido}` : 'Nuevo usuario'}
                </h3>

                <div className="row g-3">
                    <div className="col-md-6">
                        <label className="form-label">Nombre</label>
                        <input
                            className="form-control"
                            value={valores.nombre}
                            maxLength={100}
                            onChange={cambiar('nombre')}
                            required
                        />
                    </div>
                    <div className="col-md-6">
                        <label className="form-label">Apellido</label>
                        <input
                            className="form-control"
                            value={valores.apellido}
                            maxLength={150}
                            onChange={cambiar('apellido')}
                            required
                        />
                    </div>
                    <div className="col-md-6">
                        <label className="form-label">Email</label>
                        <input
                            type="email"
                            className="form-control"
                            value={valores.email}
                            maxLength={150}
                            onChange={cambiar('email')}
                            required
                        />
                    </div>
                    <div className="col-md-3">
                        <label className="form-label">
                            {editando ? 'Nueva contraseña' : 'Contraseña'}
                        </label>
                        <input
                            type="password"
                            className="form-control"
                            value={valores.password}
                            minLength={8}
                            maxLength={72}
                            onChange={cambiar('password')}
                            autoComplete="new-password"
                            placeholder={editando ? 'Sin cambios' : ''}
                            required={!editando}
                        />
                    </div>
                    <div className="col-md-3">
                        <label className="form-label">Rol</label>
                        <select
                            className="form-select"
                            value={valores.rolId}
                            onChange={cambiar('rolId')}
                            disabled={esPropio}
                        >
                            {Object.entries(ROLES).map(([id, nombre]) => (
                                <option key={id} value={id}>{nombre}</option>
                            ))}
                        </select>
                    </div>
                </div>

                <Alerta>{accion.error}</Alerta>

                <div className="d-flex gap-2 mt-3">
                    <button className="btn btn-success" disabled={accion.enviando}>
                        {editando ? 'Guardar cambios' : 'Crear usuario'}
                    </button>
                    <button type="button" className="btn btn-outline-secondary" onClick={onCancelar}>
                        Cancelar
                    </button>
                </div>
            </div>
        </form>
    )
}

function PantallaUsuarios() {
    const { usuario: actual } = useAuth()
    const cargar = useCallback(() => api.get('/api/usuarios'), [])
    const { datos, error, cargando, recargar } = useDatos(cargar)
    const [mostrandoForm, setMostrandoForm] = useState(false)
    const [editando, setEditando] = useState(null)
    const cambio = useAccion(recargar)

    const alternarActivo = (usuario) => {
        const accion = usuario.activo ? 'dar de baja' : 'dar de alta'

        if (!window.confirm(`¿Querés ${accion} a ${usuario.nombre} ${usuario.apellido}?`)) {
            return
        }

        cambio.ejecutar(() => api.put(`/api/usuarios/${usuario.id}`, {
            nombre: usuario.nombre,
            apellido: usuario.apellido,
            email: usuario.email,
            rolId: usuario.rolId,
            activo: !usuario.activo
        }))
    }

    const cerrarFormulario = () => {
        setMostrandoForm(false)
        setEditando(null)
    }

    const usuarios = [...(datos ?? [])].sort((a, b) =>
        `${a.apellido} ${a.nombre}`.localeCompare(`${b.apellido} ${b.nombre}`, 'es'))

    return (
        <div>
            <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
                <div>
                    <h2 className="h3 mb-1">Usuarios</h2>
                    <p className="text-secondary mb-0">
                        Alta, baja y modificación de las personas que usan el sistema.
                    </p>
                </div>

                {!mostrandoForm && !editando && (
                    <button className="btn btn-success" onClick={() => setMostrandoForm(true)}>
                        + Nuevo usuario
                    </button>
                )}
            </div>

            {(mostrandoForm || editando) && (
                <FormularioUsuario
                    key={editando?.id ?? 'nuevo'}
                    usuario={editando}
                    esPropio={editando?.id === actual.id}
                    onCancelar={cerrarFormulario}
                    onGuardado={() => {
                        cerrarFormulario()
                        recargar()
                    }}
                />
            )}

            <Alerta>{error || cambio.error}</Alerta>

            <div className="card">
                <div className="card-body">
                    {cargando ? (
                        <Cargando />
                    ) : (
                        <div className="table-responsive">
                            <table className="table align-middle">
                                <thead>
                                <tr>
                                    <th>Nombre</th>
                                    <th>Email</th>
                                    <th>Rol</th>
                                    <th>Estado</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                {usuarios.map((u) => (
                                    <tr key={u.id}>
                                        <td>{u.nombre} {u.apellido}</td>
                                        <td>{u.email}</td>
                                        <td>{textoRol(u.rolId)}</td>
                                        <td>
                                            <span className={`badge text-bg-${u.activo ? 'success' : 'secondary'}`}>
                                                {u.activo ? 'Activo' : 'De baja'}
                                            </span>
                                        </td>
                                        <td className="text-end text-nowrap">
                                            <button
                                                className="btn btn-sm btn-outline-primary me-2"
                                                onClick={() => {
                                                    setMostrandoForm(false)
                                                    setEditando(u)
                                                }}
                                            >
                                                Modificar
                                            </button>
                                            {u.id !== actual.id && (
                                                <button
                                                    className={`btn btn-sm ${u.activo ? 'btn-outline-danger' : 'btn-outline-success'}`}
                                                    disabled={cambio.enviando}
                                                    onClick={() => alternarActivo(u)}
                                                >
                                                    {u.activo ? 'Dar de baja' : 'Dar de alta'}
                                                </button>
                                            )}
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

export default PantallaUsuarios
