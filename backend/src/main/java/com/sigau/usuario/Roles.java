package com.sigau.usuario;

public final class Roles {

    private Roles() {
    }

    public static final int INSPECTOR = 1;
    public static final int ADMINISTRATIVO = 2;
    public static final int ADMINISTRADOR = 3;

    public static final String NOMBRE_INSPECTOR = "INSPECTOR";
    public static final String NOMBRE_ADMINISTRATIVO = "ADMINISTRATIVO";
    public static final String NOMBRE_ADMINISTRADOR = "ADMINISTRADOR";

    public static boolean esInspector(Integer rolId) {
        return rolId != null && rolId == INSPECTOR;
    }

    // El administrador hace todo lo que hace el personal administrativo
    // y además gestiona usuarios.
    public static boolean esPersonalAdministrativo(Integer rolId) {
        return rolId != null
                && (rolId == ADMINISTRATIVO || rolId == ADMINISTRADOR);
    }
}
