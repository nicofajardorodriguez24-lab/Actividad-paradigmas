package co.edu.poli.actividad1.servicios;

import co.edu.poli.actividad1.model.Medicamento;

public interface OperacionArchivo {

    /**
     * Serializa un arreglo de Medicamento en un archivo
     * @param medicamentos arreglo de medicamentos a guardar
     * @param path ruta del archivo
     * @param nombre nombre del archivo
     * @return mensaje de éxito o error
     */
    public String serializar(Medicamento[] medicamentos, String path, String nombre);

    /**
     * Deserializa un archivo en un arreglo de Medicamento
     * @param path ruta del archivo
     * @param nombre nombre del archivo
     * @return arreglo de Medicamento cargado desde archivo
     */
    public Medicamento[] deserializar(String path, String nombre);
}
