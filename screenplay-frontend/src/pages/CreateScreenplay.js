import React, { useState } from "react";
import api from "../api"; // Axios instance

function CreateScreenplay() {
  const [formData, setFormData] = useState({
    title: "",
    logline: "",
    content: "",
  });

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const token = localStorage.getItem("token"); // Retrieve JWT
      const response = await api.post("/screenplays", formData, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
      alert("Screenplay created successfully!");
    } catch (error) {
      alert("Error creating screenplay. Please try again.");
    }
  };

  return (
    <div className="form-container">
      <h1>Create Screenplay</h1>
      <form onSubmit={handleSubmit}>
        <input type="text" name="title" placeholder="Title" onChange={handleChange} required />
        <textarea name="logline" placeholder="Enter logline (max 500 chars)" onChange={handleChange} required />
        <textarea name="content" placeholder="Write your screenplay..." onChange={handleChange} required />
        <button type="submit">Create</button>
      </form>
    </div>
  );
}

export default CreateScreenplay;
