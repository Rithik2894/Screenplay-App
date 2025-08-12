import React from "react";
import { Routes, Route } from "react-router-dom";
import Home from "./pages/Home";
import Register from "./pages/Register";
import Login from "./pages/Login";
import Navbar from "./components/Navbar"; // Import Navbar
import ScreenplayEditor from "./components/ScreenplayEditor";
import ScreenplayView from "./pages/ScreenplayView";

function App() {
  return 	(
	    <>
	      <Navbar /> {/* Add Navbar at the top */}
	      <Routes>
	        <Route path="/" element={<Home />} />
	        <Route path="/register" element={<Register />} />
	        <Route path="/login" element={<Login />} />
			<Route path="/editor" element={<ScreenplayEditor />} />
			<Route path="/screenplay/:id" element={<ScreenplayView />} />
			<Route path="/editor/:screenplayId" element={<ScreenplayEditor />} />
	      </Routes>
	    </>
	  );
  }


export default App;
