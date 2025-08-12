import React from "react";
import { Link } from "react-router-dom";
import "./Navbar.css"; // Import styles

const Navbar = () => {
  return (
    <nav>
      <h2>Screenplay App</h2>
      <ul>
        <li><Link to="/">Home</Link></li>
        <li><Link to="/register">Register</Link></li>
        <li><Link to="/login">Login</Link></li>
      </ul>
    </nav>
  );
};

export default Navbar;
