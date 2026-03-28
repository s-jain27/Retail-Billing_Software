import './Login.css';
import { useContext, useState } from "react";
import toast from "react-hot-toast";
import { login } from "../../Service/AuthService.js";
import { useNavigate } from "react-router-dom";
import { AppContext } from "../../context/AppContext.jsx";

const Login = () => {

    const { setAuthData } = useContext(AppContext);
    const navigate = useNavigate();

    const [loading, setLoading] = useState(false);
    const [data, setData] = useState({
        email: "",
        password: "",
    });

    const onChangeHandler = (e) => {
        const { name, value } = e.target;
        setData(prev => ({ ...prev, [name]: value }));
    };

    const onSubmitHandler = async (e) => {
        e.preventDefault();
        setLoading(true);

        try {
            const response = await login(data);

            if (response.status === 200) {
                toast.success("Login successful");

                localStorage.setItem("token", response.data.token);
                localStorage.setItem("role", response.data.role);

                setAuthData(response.data.token, response.data.role);

                navigate("/dashboard");
            }
        } catch (error) {
            toast.error("Email/Password Invalid");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-background">

            <div className="wrapper">

                {/* LEFT */}
                <div className="lpanel">
                  <div className="logo">
    <div className="logo-box">
        <svg viewBox="0 0 24 24" width="22" height="22">
            <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4z"
                  fill="none" stroke="#111" strokeWidth="2"/>
            <line x1="3" y1="6" x2="21" y2="6"
                  stroke="#111" strokeWidth="2"/>
            <path d="M16 10a4 4 0 01-8 0"
                  fill="none" stroke="#111" strokeWidth="2"/>
        </svg>
    </div>

    <div>
        <div className="lname">ShopEase</div>
        <div className="lsub">Smart Retail Billing System</div>
    </div>
</div>

                    <div className="tagline">
                        Smart billing for <span style={{color:"#e8a020"}}>modern retail</span> — <br />
                        fast, simple & powerful.
                    </div>
                </div>

                {/* RIGHT */}
                <div className="rpanel">

                    <h2>Sign in</h2>
                    <p>Access your dashboard</p>

                    <form onSubmit={onSubmitHandler}>

                        <label className="label">EMAIL ADDRESS</label>
                        <input
                            type="email"
                            name="email"
                            className="input"
                            placeholder="yourname@example.com"
                            value={data.email}
                            onChange={onChangeHandler}
                            required

                        />

                        <label className="label">PASSWORD</label>
                        <input
                            type="password"
                            name="password"
                            className="input"
                            placeholder="********"
                            value={data.password}
                            onChange={onChangeHandler}
                            required

                        />

                        <button className="btn-login" disabled={loading}>
                            {loading ? "Loading..." : "Sign in "}
                        </button>

                    </form>

                </div>

            </div>

        </div>
    );
};

export default Login;