const claveBorrador = "cumbre-cafe.pedido";
const camposLinea = ["productoId", "cantidad", "tamanoId", "lecheId", "extraId"];

if (document.querySelector("[data-pedido-guardado]")) {
    borrarBorrador();
}

const formulario = document.querySelector("form[data-restaurar-borrador]");

if (formulario) {
    const restaurar = formulario.dataset.restaurarBorrador === "true";

    if (restaurar) {
        restaurarBorrador(formulario);
    }

    for (const linea of formulario.querySelectorAll("[data-linea-pedido]")) {
        const producto = linea.querySelector("[data-producto]");

        ajustarPersonalizacion(linea);
        producto.addEventListener("change", () => ajustarPersonalizacion(linea));
    }

    formulario.addEventListener("input", () => guardarBorrador(formulario));
    formulario.addEventListener("change", () => guardarBorrador(formulario));
    formulario.addEventListener("submit", () => guardarBorrador(formulario));

    if (!restaurar) {
        guardarBorrador(formulario);
    }
}

function ajustarPersonalizacion(linea) {
    const producto = linea.querySelector("[data-producto]");
    const personalizacion = linea.querySelector("[data-personalizacion]");
    const esBebida = producto.selectedOptions[0]?.dataset.bebida === "true";

    personalizacion.hidden = !esBebida;

    for (const opcion of personalizacion.querySelectorAll("select")) {
        opcion.disabled = !esBebida;

        if (!esBebida) {
            opcion.value = "";
        } else if (!opcion.value) {
            const predeterminada = opcion.querySelector('[data-predeterminada="true"]');
            if (predeterminada) {
                opcion.value = predeterminada.value;
            }
        }
    }
}

function campoDe(linea, nombre) {
    return linea.querySelector(`[name$=".${nombre}"]`);
}

function guardarBorrador(formulario) {
    const lineas = Array.from(formulario.querySelectorAll("[data-linea-pedido]"), linea =>
        Object.fromEntries(camposLinea.map(nombre => [nombre, campoDe(linea, nombre).value]))
    );
    const metodoPago = formulario.elements.namedItem("metodoPago").value;

    try {
        sessionStorage.setItem(claveBorrador, JSON.stringify({ lineas, metodoPago }));
    } catch {
        // El formulario sigue funcionando si el navegador bloquea el almacenamiento.
    }
}

function restaurarBorrador(formulario) {
    let borrador;

    try {
        borrador = JSON.parse(sessionStorage.getItem(claveBorrador));
    } catch {
        return;
    }

    if (!Array.isArray(borrador?.lineas) || borrador.lineas.length === 0) {
        return;
    }

    const primeraLinea = formulario.querySelector("[data-linea-pedido]");
    const plantilla = primeraLinea.cloneNode(true);
    let ultimaLinea = primeraLinea;

    for (const [indice, datos] of borrador.lineas.entries()) {
        const linea = indice === 0 ? primeraLinea : plantilla.cloneNode(true);

        linea.querySelector("legend").textContent = `Producto ${indice + 1}`;

        for (const nombre of camposLinea) {
            const campo = campoDe(linea, nombre);
            campo.name = `lineas[${indice}].${nombre}`;
            campo.id = `linea-${indice}-${nombre}`;
            campo.value = datos[nombre] ?? "";
        }

        const quitar = linea.querySelector('button[name="quitar"]');
        quitar.value = indice;
        quitar.hidden = borrador.lineas.length === 1;

        if (indice > 0) {
            ultimaLinea.after(linea);
        }
        ultimaLinea = linea;
    }

    formulario.elements.namedItem("metodoPago").value = borrador.metodoPago ?? "";
}

function borrarBorrador() {
    try {
        sessionStorage.removeItem(claveBorrador);
    } catch {
        // El pedido ya se guardó aunque el navegador bloquee el almacenamiento.
    }
}