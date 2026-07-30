import { GoogleOAuthProvider, GoogleLogin, type CredentialResponse } from '@react-oauth/google';

// Vite lee las variables de entorno usando import.meta.env
const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

const Login = () => {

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
                console.log("¡Respuesta del servidor!", datos);

                // Guardamos el JWT en el navegador
                localStorage.setItem("token", datos.jwt);
                alert(`¡Bienvenido ${datos.nombre}!`);

            } else {
                console.error("Falló la autenticación en el backend.");
            }
        } catch (error) {
            console.error("Error al conectar con Spring Boot:", error);
        }
    };

    return (
        <GoogleOAuthProvider clientId={GOOGLE_CLIENT_ID}>
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', marginTop: '50px' }}>
                <h2>Iniciar sesión en Uargflow</h2>
                <GoogleLogin
                    onSuccess={manejarRespuestaGoogle}
                    onError={() => {
                        console.log('El inicio de sesión de Google falló');
                    }}
                    useOneTap
                />
            </div>
        </GoogleOAuthProvider>
    );
};

export default Login;