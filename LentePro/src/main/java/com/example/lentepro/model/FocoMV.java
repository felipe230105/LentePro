package com.example.lentepro.model;

/**
 * Clase que representa un foco de iluminación profesional disponible para arriendo en LentePro.
 * Hereda los atributos y comportamientos base de EquipoMV.
 */

public class FocoMV extends EquipoMV{

    private static final int POTENCIA_MIN = 50;
    private static final int POTENCIA_MAX = 1000;

    public static String TIPO_EQUIPO = "Foco";

    private int potenciaWatts;
    private String tipoLuz;

    /**
     * Constructor principal de la clase Foco.
     * Inicializa los atributos heredados mediante la superclase y valida los propios usando sus setters.
     *
     * @param id            Código identificador del foco.
     * @param marca         Marca del foco.
     * @param modelo        Modelo del foco.
     * @param estado        Estado actual del arriendo.
     * @param diasArriendo  Cantidad de días de arriendo.
     * @param rut_cliente   RUT del cliente asociado al arriendo.
     * @param potenciaWatts Potencia del foco en watts (entre 50 y 1000).
     * @param tipoLuz       Tipo de luz emitida ("Cálida", "Fría" o "RGB").
     */


    public FocoMV(String id, String marca, String modelo, String estado, int diasArriendo, int rut_cliente, int potenciaWatts, String tipoLuz) {
        super(id, marca, modelo, estado, diasArriendo, rut_cliente);
         setPotenciaWatts(potenciaWatts);
        setTipoLuz(tipoLuz);
    }

    /**
     * Obtiene el nombre del tipo de equipo correspondiente a esta clase.
     *
     * @return La cadena constante "Foco".
     */

    public String getTipoEquipo() {
        return TIPO_EQUIPO;
    }

    /**
     * Obtiene la potencia del foco en watts.
     *
     * @return Potencia en watts.
     */

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    /**
     * Asigna la potencia del foco validando que se encuentre dentro del rango
     * permitido por las constantes POTENCIA_MIN (50) y POTENCIA_MAX (1000).
     *
     * @param potenciaWatts Potencia en watts.
     * @throws IllegalArgumentException Si la potencia es menor a 50 W o mayor a 1000 W.
     */

    public void setPotenciaWatts(int potenciaWatts) {
        if (potenciaWatts > POTENCIA_MAX || potenciaWatts < POTENCIA_MIN)  {
            throw new IllegalArgumentException("La potencia debe de estar entre los 50 W a 1000 W");
        }
        this.potenciaWatts = potenciaWatts;
    }

    /**
     * Obtiene el tipo de luz del foco.
     *
     * @return El tipo de luz.
     */

    public String getTipoLuz() {
        return tipoLuz;
    }

    /**
     * Asigna el tipo de luz validando que no sea nulo ni vacío y que corresponda
     * a una de las opciones permitidas ("Cálida", "Fría" o "RGB").
     *
     * @param tipoLuz Tipo de luz del foco.
     * @throws IllegalArgumentException Si el tipo de luz es nulo, vacío o no coincide con los valores permitidos.
     */

    public void setTipoLuz(String tipoLuz) {
        if (tipoLuz == null || tipoLuz.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de luz no puede estar vacío");
        }
        if (!tipoLuz.equals("Cálida")
                && !tipoLuz.equals("Fría")
                && !tipoLuz.equals("RGB")) {
            throw new IllegalArgumentException("El tipo de luz debe ser: Cálida, Fría o RGB");
        }
        this.tipoLuz = tipoLuz;
    }

    /**
     * Calcula el costo total del arriendo del foco a razón de $10.000 por día,
     * sumando un cargo fijo adicional de $3.000 si es de luz RGB.
     *
     * @return El costo total del arriendo en pesos.
     */

    @Override
    public int calcularCostoTotal() {
        int total = this.diasArriendo * 10000;
        if (this.tipoLuz != null && this.tipoLuz.equalsIgnoreCase("RGB")) {
            total += 3000;
        }
        return total;
    }

}
