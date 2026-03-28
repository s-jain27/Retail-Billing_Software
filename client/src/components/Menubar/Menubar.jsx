import './Menubar.css';
import { assets } from "../../assets/assets.js";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useContext } from "react";
import { AppContext } from "../../context/AppContext.jsx";

const Menubar = () => {
    const navigate = useNavigate();
    const location = useLocation();
    const { setAuthData, auth } = useContext(AppContext);

    const logout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("role");
        setAuthData(null, null);
        navigate("/login");
    };

    const isActive = (path) => location.pathname === path;

    const isAdmin = auth?.role === "ROLE_ADMIN";

    return (
        <nav className="navbar navbar-expand-lg navbar-dark px-2">
           <a className="navbar-brand d-flex align-items-center gap-2" href="#">
    
    <div className="logo-box">
        <svg viewBox="0 0 24 24">
            <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4z"/>
            <line x1="3" y1="6" x2="21" y2="6"/>
            <path d="M16 10a4 4 0 01-8 0"/>
        </svg>
    </div>

    <span className="brand-text">ShopEase</span>

</a>

            <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span className="navbar-toggler-icon"></span>
            </button>

            <div className="collapse navbar-collapse p-2" id="navbarNav">

                {/* LEFT LINKS */}
                <ul className="navbar-nav me-auto mb-2 mb-lg-0">

                    <li className="nav-item">
                        <Link className={`nav-link ${isActive('/dashboard') ? 'fw-bold active-link' : ''}`} to="/dashboard">
                            Dashboard
                        </Link>
                    </li>

                    <li className="nav-item">
                        <Link className={`nav-link ${isActive('/explore') ? 'fw-bold active-link' : ''}`} to="/explore">
                            Explore
                        </Link>
                    </li>

                    {isAdmin && (
                        <>
                            <li className="nav-item">
                                <Link className={`nav-link ${isActive('/items') ? 'fw-bold active-link' : ''}`} to="/items">
                                    Manage Items
                                </Link>
                            </li>

                            <li className="nav-item">
                                <Link className={`nav-link ${isActive('/category') ? 'fw-bold active-link' : ''}`} to="/category">
                                    Manage Categories
                                </Link>
                            </li>

                            <li className="nav-item">
                                <Link className={`nav-link ${isActive('/users') ? 'fw-bold active-link' : ''}`} to="/users">
                                    Manage Users
                                </Link>
                            </li>
                        </>
                    )}

                    <li className="nav-item">
                        <Link className={`nav-link ${isActive('/orders') ? 'fw-bold active-link' : ''}`} to="/orders">
                            Order History
                        </Link>
                    </li>
                </ul>

                {/* RIGHT PROFILE */}
                <ul className="navbar-nav ms-auto me-3 me-lg-4">
                    <li className="nav-item dropdown">

                        <a href="#" className="nav-link dropdown-toggle" data-bs-toggle="dropdown">
                            <img src={assets.profile} alt="" height={32} width={32} />
                        </a>

                        <ul className="dropdown-menu dropdown-menu-end">
                            <li><a href="#!" className="dropdown-item">Settings</a></li>
                            <li><a href="#!" className="dropdown-item">Activity log</a></li>
                            <li><hr className="dropdown-divider" /></li>
                            <li>
                                <a href="#!" className="dropdown-item" onClick={logout}>
                                    Logout
                                </a>
                            </li>
                        </ul>

                    </li>
                </ul>

            </div>
        </nav>
    );
};

export default Menubar;