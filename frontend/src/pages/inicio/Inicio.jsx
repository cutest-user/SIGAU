const ACCESOS = [
    { nombre: 'Demandas', texto: 'Registro y seguimiento de demandas.' },
    { nombre: 'Ejemplares', texto: 'Árboles registrados y su historial.' },
    { nombre: 'Inspecciones', texto: 'Evaluaciones técnicas de los ejemplares.' },
    { nombre: 'Intervenciones', texto: 'Tareas sobre los ejemplares y su avance.' }
]

function Inicio({ onIr }) {
    return (
        <div>
            <h2 className="h3 mb-4">Panel principal</h2>

            <div className="row g-3">
                {ACCESOS.map((acceso) => (
                    <div className="col-md-6 col-xl-3" key={acceso.nombre}>
                        <div className="card h-100">
                            <div className="card-body d-flex flex-column">
                                <h3 className="h5 card-title">{acceso.nombre}</h3>
                                <p className="card-text">{acceso.texto}</p>
                                <button
                                    className="btn btn-outline-success mt-auto align-self-start"
                                    onClick={() => onIr(acceso.nombre)}
                                >
                                    Ir a {acceso.nombre.toLowerCase()}
                                </button>
                            </div>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    )
}

export default Inicio
