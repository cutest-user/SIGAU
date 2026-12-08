import useAuth from '../auth/useAuth'

// Se muestran agrupadas debajo de Demandas.
const SUBOPCIONES_DEMANDAS = [
    'Ejemplares',
    'Inspecciones',
    'Intervenciones'
]

const OPCIONES_CONSULTA = [
    'Derivaciones',
    'Certificaciones',
    'Reportes'
]

function Sidebar({ pagina, abierto, onCambiarPagina }) {
    const { esAdministrador } = useAuth()

    const boton = (opcion, clases = '') => (
        <button
            key={opcion}
            className={`nav-link text-start ${clases} ${pagina === opcion ? 'active' : ''}`}
            onClick={() => onCambiarPagina(opcion)}
        >
            {opcion}
        </button>
    )

    return (
        <aside
            className={`bg-light border-end p-3 ${abierto ? 'd-block' : 'd-none d-md-block'}`}
            style={{ minWidth: '230px' }}
        >
            <nav className="nav flex-column">
                {boton('Inicio')}

                <div className="text-secondary small fw-bold mt-3 mb-2">
                    GESTIÓN DE DEMANDAS
                </div>

                {boton('Demandas')}

                <div className="nav flex-column ms-3 ps-2 border-start border-2">
                    {SUBOPCIONES_DEMANDAS.map((opcion) => boton(opcion, 'py-1 small'))}
                </div>

                <div className="text-secondary small fw-bold mt-3 mb-2">
                    CIERRE Y CONSULTA
                </div>

                {OPCIONES_CONSULTA.map((opcion) => boton(opcion))}

                {esAdministrador && (
                    <>
                        <div className="text-secondary small fw-bold mt-3 mb-2">
                            ADMINISTRACIÓN
                        </div>

                        {boton('Usuarios')}
                    </>
                )}
            </nav>
        </aside>
    )
}

export default Sidebar
