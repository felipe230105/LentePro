package com.example.lentepro.model;

public class ClienteMV {

    /**
     * Clase que representa a un cliente registrado en LentePro.
     * Un cliente puede estar asociado a uno o varios equipos en arriendo.
     */

    private String nombre, apellidoPaterno, apellidoMaterno, dv;
    private int rut, fono;

    /**
     * Constructor principal de la clase ClienteMV.
     * Inicializa los atributos obligatorios mediante sus setters para aplicar validaciones,
     * mientras que el apellido materno se asigna directamente al ser opcional.
     *
     * @param nombre          Nombre del cliente.
     * @param apellidoPaterno Apellido paterno del cliente.
     * @param apellidoMaterno Apellido materno del cliente (opcional).
     * @param dv              Dígito verificador del RUT (0-9 o K).
     * @param rut             Número de RUT del cliente (sin dígito verificador).
     * @param fono            Número de teléfono del cliente.
     */

    public ClienteMV(String nombre, String apellidoPaterno, String apellidoMaterno, String dv, int rut, int fono) {
        setNombre(nombre);
       setApellidoPaterno(apellidoPaterno);
        this.apellidoMaterno = apellidoMaterno;
        setDv(dv);
        setRut(rut);
        setFono(fono);
    }

    /**
     * Obtiene el nombre del cliente.
     *
     * @return El nombre del cliente.
     */

    public String getNombre() {
        return nombre;
    }
    /**
     * Asigna el nombre del cliente validando que no sea nulo ni esté vacío.
     *
     * @param nombre Nombre del cliente.
     * @throws IllegalArgumentException Si el nombre es nulo o está vacío.
     */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isEmpty() ||nombre.length()==0) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        this.nombre = nombre;
    }

    /**
     * Obtiene el apellido paterno del cliente.
     *
     * @return El apellido paterno del cliente.
     */

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    /**
     * Asigna el apellido paterno del cliente validando que no sea nulo ni esté vacío.
     *
     * @param apellidoPaterno Apellido paterno del cliente.
     * @throws IllegalArgumentException Si el apellido paterno es nulo o está vacío.
     */

    public void setApellidoPaterno(String apellidoPaterno) {
        if (apellidoPaterno == null || apellidoPaterno.isEmpty() ||apellidoPaterno.length()==0) {
            throw new IllegalArgumentException("El apellido no puede estar vacio");
        }
        this.apellidoPaterno = apellidoPaterno;
    }

    /**
     * Obtiene el apellido materno del cliente.
     *
     * @return El apellido materno del cliente (puede ser nulo o vacío).
     */

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    /**
     * Asigna el apellido materno del cliente.
     *
     * @param apellidoMaterno Apellido materno del cliente.
     */

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    /**
     * Obtiene el dígito verificador del RUT del cliente.
     *
     * @return El dígito verificador.
     */

    public String getDv() {
        return dv;
    }

    /**
     * Asigna el dígito verificador validando que no esté vacío, que tenga exactamente
     * un carácter y que corresponda a un dígito del 0 al 9 o a la letra "K".
     *
     * @param dv Dígito verificador del RUT.
     * @throws IllegalArgumentException Si el DV es nulo, vacío, mide más de 1 carácter o no es un carácter válido.
     */

    public void setDv(String dv) {
        if (dv == null || dv.isEmpty() ||dv.length()==0) {
            throw new IllegalArgumentException("El dv es obligatorio");
        }

        if (!(dv.length() ==1)) {
            throw new IllegalArgumentException("el dv debe ser de un solo caracter");
        }

        if (!dv.equals("K")
                && !dv.equals("0")
                && !dv.equals("1")
                && !dv.equals("2")
                && !dv.equals("3")
                && !dv.equals("4")
                && !dv.equals("5")
                && !dv.equals("6")
                && !dv.equals("7")
                && !dv.equals("8")
                && !dv.equals("9")) {
            throw new IllegalArgumentException("el dv debe ser debe tener un numero del 0 al 9 o una k");

        }
        this.dv = dv;
    }

    /**
     * Obtiene el número de RUT del cliente (sin dígito verificador).
     *
     * @return El RUT del cliente.
     */

    public int getRut() {
        return rut;
    }

    public void setRut(int rut) {
        this.rut = rut;
    }

    /**
     * Asigna el número de RUT del cliente.
     *
     * @param  'RUT' del cliente.
     */

    public int getFono() {
        return fono;
    }

    /**
     * Asigna el número de RUT del cliente.
     *
     * @param 'RUT' del cliente.
     */

    public void setFono(int fono) {
        this.fono = fono;
    }
}
