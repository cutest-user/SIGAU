import { useCallback } from 'react'
import { api } from '../../api/cliente'
import { formatearFecha, nombreCompleto, textoEstado } from '../../api/formatos'
import Alerta from '../../components/Alerta'
import Cargando from '../../components/Cargando'
import InsigniaEstado from '../../components/InsigniaEstado'
import useDatos from '../../hooks/useDatos'

function PantallaDerivaciones({ onVerDemanda }) {
    const cargar = useCallback(() => api.get('/api/derivaciones'), [])
    const { datos, error, cargando } = useDatos(cargar)
    const derivaciones = [...(datos ?? [])].sort((a, b) => b.id - a.id)

    return (
        <div>
            <div className="mb-4">
                <h2 className="h3 mb-1">Derivaciones a sistemas externos</h2>
                <p className="text-secondary mb-0">
                    Demandas certificadas enviadas a otros sistemas (147, SAP, Arbopedia).
                    Se registran desde el detalle de cada demanda.
                </p>
            </div>

            <Alerta>{error}</Alerta>

            <div className="card">
                <div className="card-body">
                    {cargando ? (
                        <Cargando />
                    ) : (
                        <div className="table-responsive">
                            <table className="table table-hover align-middle">
                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Demanda</th>
                                    <th>Sistema</th>
                                    <th>Fecha</th>
                                    <th>Estado</th>
                                    <th>Derivó</th>
                                </tr>
                                </thead>
                                <tbody>
                                {derivaciones.length === 0 && (
                                    <tr>
                                        <td colSpan="6" className="text-center text-secondary py-4">
                                            No hay derivaciones registradas.
                                        </td>
                                    </tr>
                                )}
                                {derivaciones.map((d) => (
                                    <tr key={d.id}>
                                        <td>{d.id}</td>
                                        <td>
                                            <button
                                                className="btn btn-link p-0"
                                                onClick={() => onVerDemanda(d.demanda.id)}
                                            >
                                                #{d.demanda.id}
                                            </button>
                                        </td>
                                        <td>{textoEstado(d.sistemaDestino)}</td>
                                        <td>{formatearFecha(d.fecha)}</td>
                                        <td><InsigniaEstado valor="DERIVADO" /></td>
                                        <td>{nombreCompleto(d.usuario)}</td>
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

export default PantallaDerivaciones
