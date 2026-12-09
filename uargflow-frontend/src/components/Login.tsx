import { useState } from 'react';
import { GoogleOAuthProvider, GoogleLogin, googleLogout, type CredentialResponse } from '@react-oauth/google';

// Vite lee las variables de entorno usando import.meta.env
const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

const Login = () => {
    const [autenticado, setAutenticado] = useState(() => Boolean(localStorage.getItem("token")));
    const [oneTapHabilitado, setOneTapHabilitado] = useState(() => sessionStorage.getItem("logout_manual") !== "true");

    const manejarRespuestaGoogle = async (credencialResponse: CredentialResponse) => {
        // Obtenemos el token criptográfico que nos dio Google
        const tokenDeGoogle = credencialResponse.credential;

        if (!tokenDeGoogle) {
            console.error("No se recibió el token de Google");
            return;
        }

        try {
            // Se lo enviamos a nuestro backend de Spring Boot (que corre en el 8080)
            const respuesta = await fetch("http://localhost:8080/api/auth/google", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ token: tokenDeGoogle })
            });

            if (respuesta.ok) {
                const datos = await respuesta.json();

                // Guardamos el JWT en el navegador
                localStorage.setItem("token", datos.jwt);
                sessionStorage.removeItem("logout_manual");
                setAutenticado(true);
                setOneTapHabilitado(true);
                alert(`¡Bienvenido ${datos.nombre}!`);

            } else {
                console.error("Falló la autenticación en el backend.");
            }
        } catch (error) {
            console.error("Error al conectar con Spring Boot:", error);
        }
    };

    const cerrarSesion = async () => {
        const token = localStorage.getItem("token");
        try {
            if (token) {
                const respuesta = await fetch("http://localhost:8080/api/auth/logout", {
                    method: "POST",
                    headers: { Authorization: `Bearer ${token}` },
                });
                if (!respuesta.ok) {
                    throw new Error("No se pudo invalidar el JWT en el servidor");
                }
            }
        } catch (error) {
            console.error(error);
            alert("Se cerró la sesión local, pero no se pudo confirmar la revocación del token.");
        } finally {
            localStorage.removeItem("token");
            sessionStorage.setItem("logout_manual", "true");
            setAutenticado(false);
            setOneTapHabilitado(false);
            googleLogout();
        }
    };

    const probarEndpointPublico = async () => {
        try {
            // No le enviamos NINGÚN header de autorización
            const respuesta = await fetch("http://localhost:8080/api/test/publico", {
                method: "GET"
            });

            // Leemos el texto de la respuesta
            const texto = await respuesta.text();
            console.log("Respuesta PÚBLICA:", texto);
        } catch (error) {
            console.error("Error en público:", error);
        }
    }

    const probarEndpointPrivado = async () => {
        try {
            const token = localStorage.getItem("token");

            const respuesta = await fetch("http://localhost:8080/api/test/privado", {
                method: "GET",
                headers: {
                    'Authorization': `Bearer ${token}` // Aquí sí va el token real
                },
            });

            // Si el token falló, el status será 401 o 403
            if (respuesta.ok) {
                const texto = await respuesta.text();
                console.log("Respuesta PRIVADA exitosa:", texto);
            } else {
                console.error("Acceso denegado a la ruta privada. Status:", respuesta.status);
            }
        } catch (error) {
            console.error("Error en privado:", error);
        }
    }

    return (
        <>
            <GoogleOAuthProvider clientId={GOOGLE_CLIENT_ID}>
                <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', marginTop: '50px', gap: '20px' }}>
                    <h2>Iniciar sesión en Uargflow</h2>

                    {/* Botón de Google */}
                    <GoogleLogin
                        onSuccess={manejarRespuestaGoogle}
                        onError={() => {
                            console.log('El inicio de sesión de Google falló');
                        }}
                        useOneTap={!autenticado && oneTapHabilitado}
                    />

                    {autenticado && (
                        <button onClick={cerrarSesion}>Cerrar sesión</button>
                    )}

                    {/* --- SECCIÓN DE PRUEBAS --- */}
                    <div style={{ marginTop: '30px', display: 'flex', gap: '15px' }}>
                        <button
                            onClick={probarEndpointPublico}
                            style={{ padding: '10px 15px', cursor: 'pointer', backgroundColor: '#e0e0e0', border: 'none', borderRadius: '5px' }}
                        >
                            Probar Público (Sin llave)
                        </button>

                        <button
                            onClick={probarEndpointPrivado}
                            style={{ padding: '10px 15px', cursor: 'pointer', backgroundColor: '#4CAF50', color: 'white', border: 'none', borderRadius: '5px' }}
                        >
                            Probar Privado (Con Token)
                        </button>
                    </div>

                </div>
            </GoogleOAuthProvider>
        </>
    );
};

export default Login;
