package com.example.lentepro.model;


/**
 * Clase abstracta que representa un equipo fotográfico o de iluminación
 * disponible para arriendo en LentePro.
 */

public abstract class  EquipoMV {

    public static final int DiasMin = 1;
    public static final int DiasMax = 30;

    protected String id, marca, modelo, estado;
    protected int diasArriendo, rut_cliente;


    /**
     * Constructor principal de la clase EquipoMV.
     * Inicializa todos los atributos delegando las validaciones a sus respectivos métodos setters.
     *
     * @param id           Código identificador del equipo (formato EQXX).
     * @param marca        Marca del equipo.
     * @param modelo       Modelo del equipo.
     * @param estado       Estado actual del arriendo.
     * @param diasArriendo Cantidad de días de arriendo (entre 1 y 30).
     * @param rut_cliente  RUT del cliente asociado al arriendo.
     */


    public EquipoMV(String id, String marca, String modelo, String estado, int diasArriendo, int rut_cliente) {
        setId(id);
        setMarca(marca);
        setModelo(modelo);
        setEstado(estado);
        setDiasArriendo(diasArriendo);
        setRut_cliente(rut_cliente);
    }

    /**
     * Obtiene el código identificador del equipo.
     *
     * @return El ID del equipo.
     */

    public String getId() {
        return id;
    }

    /**
     * Asigna el código identificador del equipo eliminando espacios sobrantes.
     * Valida que no sea nulo ni vacío, que comience con "EQ" y que tenga exactamente 4 caracteres.
     *
     * @param id Nuevo identificador del equipo.
     * @throws IllegalArgumentException Si el ID es nulo/vacío, no empieza con "EQ" o no mide 4 caracteres.
     */


    public void setId(String id) {
        if (id == null || id.length() == 0 || id.isEmpty()) {
            throw new IllegalArgumentException("El id es obligatorio.");

        }else if (!id.startsWith("EQ")) {
            throw new IllegalArgumentException("El id debe empezar con 'EQ.'");

        } else if (id.length()!=4 ){
            throw new IllegalArgumentException("El id debe tener 4 caracteres.");
        }
        this.id = id.trim();
    }

    /**
     * Obtiene la marca del equipo.
     *
     * @return La marca del equipo.
     */

    public String getMarca() {
        return marca;
    }

    /**
     * Asigna la marca del equipo eliminando espacios en blanco al inicio y al final.
     * Valida que el campo no sea nulo ni esté vacío.
     *
     * @param marca Nueva marca del equipo.
     * @throws IllegalArgumentException Si la marca es nula o está vacía.
     */

    public void setMarca(String marca) {
        if (marca == null || marca.trim().length() == 0  || marca.isEmpty()) {
            throw new IllegalArgumentException("El marca es obligatorio.");
        }
        this.marca = marca.trim();
    }

    /**
     * Obtiene el modelo del equipo.
     *
     * @return El modelo del equipo.
     */

    public String getModelo() {
        return modelo;
    }

    /**
     * Asigna el modelo del equipo eliminando espacios en blanco al inicio y al final.
     * Valida que el campo no sea nulo ni esté vacío.
     *
     * @param modelo Nuevo modelo del equipo.
     * @throws IllegalArgumentException Si el modelo es nulo o está vacío.
     */

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().length() == 0 || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    /**
     * Obtiene el estado actual del equipo.
     *
     * @return El estado del equipo.
     */

    public String getEstado() {
        return estado;
    }

    /**
     * Asigna el estado del equipo validando que no esté vacío y que corresponda
     * exactamente a uno de los estados permitidos: "Reservado", "En uso", "En revisión" o "Devuelto".
     *
     * @param estado Nuevo estado del equipo.
     * @throws IllegalArgumentException Si el estado es nulo, vacío o no coincide con los valores válidos.
     */

    public void setEstado(String estado) {
        if (estado == null || estado.trim().length() == 0 || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }else if (!estado.equals("Reservado")
                && !estado.equals("En uso")
                && !estado.equals("En revisión")
                && !estado.equals("Devuelto")) {
            throw new IllegalArgumentException("El estado debe ser :  Reservado, En uso, En revisión y Devuelto' ");
        }
        this.estado = estado;
    }


    /**
     * Obtiene la cantidad de días por los que se arrienda el equipo.
     *
     * @return Número de días de arriendo.
     */

    public int getDiasArriendo() {
        return diasArriendo;
    }

    /**
     * Asigna la cantidad de días de arriendo validando que se encuentre dentro
     * del rango permitido por las constantes DiasMin (1) y DiasMax (30).
     *
     * @param diasArriendo Cantidad de días de arriendo.
     * @throws IllegalArgumentException Si los días son menores a 1 o mayores a 30.
     */

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < DiasMin || diasArriendo > DiasMax) {
            throw new IllegalArgumentException("El dias debe ser entre 1 e 30");
        }
        this.diasArriendo = diasArriendo;
    }

    /**
     * Obtiene el RUT del cliente que arrienda el equipo.
     *
     * @return RUT del cliente (sin dígito verificador).
     */

    public int getRut_cliente() {
        return rut_cliente;
    }

    /**
     * Asigna el RUT del cliente asociado al arriendo del equipo.
     *
     * @param rut_cliente RUT del cliente.
     */

    public void setRut_cliente(int rut_cliente) {
        this.rut_cliente = rut_cliente;
    }

    /**
     * Método abstracto que obliga a las clases hijas (Cámara, Foco) a implementar
     * su propia lógica para calcular el costo total del arriendo.
     *
     * @return El costo total del arriendo en pesos.
     */

    public abstract int calcularCostoTotal();
}
