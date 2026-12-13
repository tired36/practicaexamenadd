# 📚 Apuntes de estudio · Tema 2: Flujos

> Material **para estudiar y entender**. Intenta primero los ejercicios; usa esto para repasar.

---

## 1. Qué hay en esta carpeta

| Ejercicio | Clase | Para qué sirve |
|---|---|---|
| [Ej01_DataStreams](Ej01_DataStreams.java) | `DataOutputStream` / `DataInputStream` | Guardar y leer **tipos** (int, double, String...) en binario |
| [Ej02_Pushback](Ej02_Pushback.java) | `PushbackReader` | Leer un carácter, mirarlo y **devolverlo** si no era para mí |
| [Ej03_Tokenizer](Ej03_Tokenizer.java) | `StreamTokenizer` | Trocear un texto en palabras y números |
| [Ej04_LineNumberReader](Ej04_LineNumberReader.java) | `LineNumberReader` | Leer líneas **sabiendo en qué número de línea** vas |
| [Ej05_Piped](Ej05_Piped.java) | `PipedOutputStream` / `PipedInputStream` | Pasar datos de un **hilo** a otro |
| [Ej06_ExamenTemperaturas](Ej06_ExamenTemperaturas.java) | DataStreams | Simulacro completo |

---

## 2. La idea de fondo

| | Texto (`Reader` / `Writer`) | Binario (`InputStream` / `OutputStream`) |
|---|---|---|
| El número 650 se guarda como | 3 caracteres: `'6' '5' '0'` | 4 bytes de un `int` |
| Se abre con un editor | ✅ Se lee | ❌ Sale basura |
| Ejemplo | `BufferedReader`, `LineNumberReader`, `PushbackReader` | `DataInputStream`, `DataOutputStream` |

Los flujos se **envuelven** unos en otros, como capas:
```java
new DataOutputStream( new FileOutputStream("datos.bin") )
//   └── sabe escribir tipos      └── sabe escribir bytes en un fichero
```

---

## 3. Plantillas

### DataStreams: escribir y leer hasta el final
```java
// ESCRIBIR (true = añadir al final sin borrar lo anterior)
try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(RUTA, true))) {
    dos.writeUTF(nombre);  dos.writeInt(stock);  dos.writeDouble(precio);
}

// LEER todos los registros
try (DataInputStream dis = new DataInputStream(new FileInputStream(RUTA))) {
    while (true) {
        String nombre = dis.readUTF();   int stock = dis.readInt();   double precio = dis.readDouble();
        // procesar
    }
} catch (EOFException e) {
    // ← NO es un error: es la forma normal de saber que se ha acabado el fichero
} catch (IOException e) {
    System.out.println("Error: " + e.getMessage());
}
```
⚠️ **Orden de los `catch`:** `EOFException` es "hija" de `IOException`, así que va **antes**. Si no, no compila.
⚠️ **Se lee en el mismo orden y con los mismos tipos** con que se escribió. Ver [dificiles/5_ficheros/APUNTES.md](../dificiles/5_ficheros/APUNTES.md).

### PushbackReader: "mirar sin gastar"
```java
PushbackReader pr = new PushbackReader(new FileReader(RUTA));
int c;
while ((c = pr.read()) != -1) {            // -1 = fin del fichero
    if (Character.isDigit((char) c)) {
        // es un número: sigo leyendo dígitos...
        // cuando leo uno que NO es dígito → pr.unread(c);  lo devuelvo para la siguiente vuelta
    }
}
```

### StreamTokenizer
```java
StreamTokenizer st = new StreamTokenizer(new FileReader(RUTA));
while (st.nextToken() != StreamTokenizer.TT_EOF) {
    if (st.ttype == StreamTokenizer.TT_WORD) {
        String palabra = st.sval;      // texto
    } else if (st.ttype == StreamTokenizer.TT_NUMBER) {
        double numero = st.nval;       // número (siempre double)
    }
}
// st.lineno() → en qué línea va
```

### LineNumberReader
```java
try (LineNumberReader lnr = new LineNumberReader(new FileReader(RUTA))) {
    String linea;
    while ((linea = lnr.readLine()) != null) {
        System.out.println(lnr.getLineNumber() + ": " + linea);   // el número de la línea que acaba de leer
    }
}
```

### Piped (dos hilos)
```
PipedOutputStream salida = new PipedOutputStream();
PipedInputStream  entrada = new PipedInputStream(salida);   ← se conectan
Hilo 1 (productor): escribe en salida y al acabar la CIERRA
Hilo 2 (consumidor): lee de entrada hasta -1 (o EOFException si va con DataStreams)
```
Si el productor no cierra la tubería, el consumidor se queda **esperando para siempre**.

---

## 4. Errores típicos

| Lo que pasa | Por qué |
|---|---|
| `EOFException` sin capturar | Es el final normal del fichero: captúrala (antes que `IOException`) |
| `exception EOFException has already been caught` | Pusiste `catch (IOException)` antes que `catch (EOFException)` |
| Se pierden los registros anteriores | `new FileOutputStream(RUTA)` sin `true` |
| Valores raros sin error | Lees en otro orden o con otros tipos |
| `UTFDataFormatException` | `readUTF` donde no se escribió con `writeUTF` |
| El programa se queda colgado (Piped) | No se ha cerrado la salida de la tubería |

---

## 5. Consejos

- Para cada ejercicio, pregúntate primero: **¿texto o binario?** Eso decide qué clase usar.
- En un menú con un `.bin`, el "listar", "media", "máximo" son **siempre** el mismo bucle de lectura con algo distinto dentro: escríbelo una vez bien y reutilízalo.
- Usa `try ( ... )` para que todo se cierre solo.
