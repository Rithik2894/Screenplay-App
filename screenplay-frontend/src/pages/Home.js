import React, { useState, useEffect } from "react";
import "./Home.css";  // Import styles
import api from "../api"; // For API requests
import ScreenplayCard from "../components/ScreenplayCard"; 
import { useNavigate } from "react-router-dom";

const Home = () => {
  const [screenplays, setScreenplays] = useState([]); 
  const [userScreenplays, setUserScreenplays] = useState([]);
  const navigate = useNavigate(); // Using navigate hook

  // Fetch screenplays and user-specific screenplays
  useEffect(() => {
    const fetchScreenplays = async () => {
      try {
		const token = localStorage.getItem("token");
		const userId = localStorage.getItem("userId");

		console.log("Token:", token);   // Check if token exists
		console.log("User ID:", userId);  // Check if userId exists


        // 1. Fetch ALL screenplays
        const allResponse = await api.get("/screenplays", {
          headers: { Authorization: `Bearer ${token}` }
        });

        setScreenplays(allResponse.data); // 👇 for "All Screenplays"
        console.log("All Screenplays:", allResponse.data); // Debugging log

        // 2. Fetch USER's screenplays
        if (userId) {
          const userResponse = await api.get(`/screenplays/user/${userId}`, {
            headers: { Authorization: `Bearer ${token}` }
          });

          setUserScreenplays(userResponse.data); // 👇 for "Your Screenplays"
          console.log("User Screenplays:", userResponse.data); // Debugging log
        }
      } catch (error) {
        console.error("Error fetching screenplays:", error);
      }
    };

    fetchScreenplays();
  }, []);

  // Handle creating a new screenplay
  const handleCreateNewScreenplay = async () => {
    try {
      const token = localStorage.getItem("token");
      const response = await api.post("/screenplays/new", {}, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      const newScreenplayId = response.data.id;
      navigate(`/editor/${newScreenplayId}`);
    } catch (error) {
      console.error("Error creating screenplay:", error);
      alert("Failed to create screenplay");
    }
  };

  return (
    <div className="home-container">
      {/* Hero Section */}
      <div className="hero-section">
        <h1 className="main-heading">Welcome to Screenplay App</h1>
        <p className="hero-subtitle">
          Discover and create amazing screenplays. Join our community and share your story.
        </p>
        <button className="cta-button" onClick={handleCreateNewScreenplay}>Get Started</button>
      </div>

      {/* User's Screenplays */}
      <div className="user-screenplays-section">
        <h2>Your Screenplays</h2>
        <div className="screenplay-list">
          {userScreenplays.length > 0 ? (
            userScreenplays.map((screenplay, index) => (
              <ScreenplayCard key={index} screenplay={screenplay} />
            ))
          ) : (
            <p>You haven't created any screenplays yet.</p>
          )}
        </div>
		<button className="cta-button" onClick={handleCreateNewScreenplay}>Create New Screenplay</button>
      </div>

      {/* All Screenplays */}
      <div className="screenplay-list">
        <h2>All Screenplays</h2>
        {screenplays.length > 0 ? (
          screenplays.slice(0, 20).map((screenplay, index) => (
            <div key={index} className="screenplay-card">
              <h3>{screenplay.title}</h3>
              <p className="logline">{screenplay.logline}</p>
              <button className="view-button" onClick={() => window.location.href=`/screenplay/${screenplay.id}`}>View Screenplay</button>
            </div>
          ))
        ) : (
          <p>Loading screenplays...</p>
        )}
      </div>
    </div>
  );
};

export default Home;
