import { useCallback } from 'react'
import { api } from '../../api/cliente'
import { textoEstado } from '../../api/formatos'
import Alerta from '../../components/Alerta'
import Cargando from '../../components/Cargando'
import useDatos from '../../hooks/useDatos'

function TablaConteo({ titulo, conteo, total }) {
    const filas = Object.entries(conteo ?? {})

    return (
        <div className="card h-100">
            <div className="card-body">
                <h3 className="h5 mb-3">{titulo}</h3>

                <table className="table table-sm mb-0">
                    <tbody>
                    {filas.length === 0 && (
                        <tr>
                            <td className="text-secondary">Sin datos.</td>
                        </tr>
                    )}
                    {filas.map(([clave, cantidad]) => (
                        <tr key={clave}>
                            <td>{textoEstado(clave)}</td>
                            <td className="text-end">{cantidad}</td>
                        </tr>
                    ))}
                    </tbody>
                    {total !== undefined && (
                        <tfoot>
                        <tr>
                            <th>Total</th>
                            <th className="text-end">{total}</th>
                        </tr>
                        </tfoot>
                    )}
                </table>
            </div>
        </div>
    )
}

function TarjetaMetrica({ titulo, valor, descripcion }) {
    return (
        <div className="card h-100">
            <div className="card-body">
                <h3 className="h6 text-secondary mb-2">{titulo}</h3>
                <div className="display-6">{valor}</div>
                <p className="text-secondary small mb-0">{descripcion}</p>
            </div>
        </div>
    )
}

function PantallaReportes() {
    const cargar = useCallback(() => api.get('/api/reportes'), [])
    const { datos, error, cargando } = useDatos(cargar)

    return (
        <div>
            <div className="mb-4">
                <h2 className="h3 mb-1">Reportes</h2>
                <p className="text-secondary mb-0">
                    Información básica para el seguimiento de la gestión del arbolado.
                </p>
            </div>

            <Alerta>{error}</Alerta>
            {cargando && <Cargando />}

            {datos && (
                <>
                    <div className="mb-4 p-3 rounded-3" style={{ backgroundColor: '#bfdbfe' }}>
                    <h3 className="h4 mb-3">Métricas</h3>

                    <div className="row g-3">
                        <div className="col-md-6 col-lg-4">
                            <TarjetaMetrica
                                titulo="Demandas abiertas"
                                valor={datos.seguimientoDemandas?.demandasAbiertas ?? 0}
                                descripcion="Demandas ingresadas o en gestión"
                            />
                        </div>

                        <div className="col-md-6 col-lg-4">
                            <TarjetaMetrica
                                titulo="Antigüedad promedio"
                                valor={
                                    datos.seguimientoDemandas?.antiguedadPromedioDias == null
                                        ? '—'
                                        : `${datos.seguimientoDemandas.antiguedadPromedioDias.toFixed(1)} días`
                                }
                                descripcion="Días promedio de demandas abiertas"
                            />
                        </div>

                        <div className="col-md-6 col-lg-4">
                            <TarjetaMetrica
                                titulo="Demanda más antigua"
                                valor={
                                    datos.seguimientoDemandas?.demandasAbiertas === 0
                                        ? '—'
                                        : `${datos.seguimientoDemandas?.antiguedadMaximaDias ?? 0} días`
                                }
                                descripcion="Mayor antigüedad entre las abiertas"
                            />
                        </div>

                        <div className="col-md-6 col-lg-4">
                            <TarjetaMetrica
                                titulo="Demandas con más de 30 días"
                                valor={datos.seguimientoDemandas?.demandasVencidas ?? 0}
                                descripcion="Requieren atención y seguimiento"
                            />
                        </div>

                        <div className="col-md-6 col-lg-4">
                            <TarjetaMetrica
                                titulo="Tiempo promedio de resolución"
                                valor={
                                    datos.seguimientoDemandas?.tiempoPromedioResolucionDias == null
                                        ? '—'
                                        : `${datos.seguimientoDemandas.tiempoPromedioResolucionDias.toFixed(1)} días`
                                }
                                descripcion="Demandas que llegaron a certificación"
                            />
                        </div>
                    </div>
                </div>


                    {/* Distribución de demandas */}
                    <div className="mb-4 p-3 rounded-3" style={{ backgroundColor: '#cbd5e1' }}>
                        <h3 className="h4 mb-3">Distribución de demandas</h3>

                        <div className="row g-3">
                            <div className="col-md-6 col-lg-4">
                                <TablaConteo
                                    titulo="Demandas por estado"
                                    conteo={datos.demandasPorEstado}
                                    total={datos.totalDemandas}
                                />
                            </div>

                            <div className="col-md-6 col-lg-4">
                                <TablaConteo
                                    titulo="Demandas por origen"
                                    conteo={datos.demandasPorOrigen}
                                />
                            </div>
                        </div>
                    </div>

                    {/* Gestión operativa */}
                    <div className="mb-4 p-3 rounded-3" style={{ backgroundColor: '#bbf7d0' }}>
                        <h3 className="h4 mb-3">Gestión operativa</h3>

                        <div className="row g-3">
                            <div className="col-md-6 col-lg-4">
                                <TablaConteo
                                    titulo="Intervenciones por estado"
                                    conteo={datos.intervencionesPorEstado}
                                    total={datos.totalIntervenciones}
                                />
                            </div>

                            <div className="col-md-6 col-lg-4">
                                <TablaConteo
                                    titulo="Intervenciones por tipo"
                                    conteo={datos.intervencionesPorTipo}
                                />
                            </div>
                        </div>
                    </div>

                    {/* Inventario y relevamiento */}
                    <div className="mb-4 p-3 rounded-3" style={{ backgroundColor: '#fde68a' }}>
                        <h3 className="h4 mb-3">Inventario y relevamiento</h3>

                        <div className="row g-3">
                            <div className="col-md-6 col-lg-4">
                                <TablaConteo
                                    titulo="Ejemplares por estado"
                                    conteo={datos.ejemplaresPorEstado}
                                    total={datos.totalEjemplares}
                                />
                            </div>

                            <div className="col-md-6 col-lg-4">
                                <div className="card h-100">
                                    <div className="card-body">
                                        <h3 className="h5 mb-3">Inspecciones</h3>
                                        <div className="display-6">{datos.totalInspecciones}</div>
                                        <div className="text-secondary">
                                            realizadas en total
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                </>
            )}
        </div>
    )
}

export default PantallaReportes
