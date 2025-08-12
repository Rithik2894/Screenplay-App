import React, { useEffect, useState, useRef } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { EditorContent, useEditor } from "@tiptap/react";
import StarterKit from "@tiptap/starter-kit";
import Bold from "@tiptap/extension-bold";
import Italic from "@tiptap/extension-italic";
import Underline from "@tiptap/extension-underline";
import TextAlign from "@tiptap/extension-text-align";
import Placeholder from '@tiptap/extension-placeholder';
import TextStyle from '@tiptap/extension-text-style';
import Blockquote from '@tiptap/extension-blockquote';
import api from "../api";
import "./ScreenplayEditor.css";


const ScreenplayEditor = () => {
  const navigate = useNavigate();
  const [title, setTitle] = useState("");
  const [logline, setLogline] = useState("");
  const { screenplayId, draftId } = useParams();
  const [currentScreenplay, setCurrentScreenplay] = useState(null);
  const [allDrafts, setAllDrafts] = useState([]);
  const [selectedDraft, setSelectedDraft] = useState("");
  const [draftLogline, setdraftLogline] = useState("");
  const [draftContent, setdraftContent] = useState("");
  
  
  
  
  // Add a loading state for smoother transitions
  const [isLoading, setIsLoading] = useState(false);

  const editor = useEditor({
    extensions: [
      StarterKit,
      Bold,
      Italic,
      Underline,
      TextAlign.configure({ types: ["paragraph"] }),
	  Placeholder.configure({
	    placeholder: 'Write your screenplay here...',
	    emptyEditorClass: 'is-empty',
	    showOnlyWhenEditable: true,
	    showOnlyCurrent: false,
	  }),

      TextStyle,
      Blockquote,
    ]
  });

  // Function to add character name before dialogue with centered and bold formatting
  const addCharacterDialogue = () => {
    const characterName = prompt("Enter character name:");
    if (characterName) {
      // Insert character name centered and bold
      editor.chain().focus().insertContent(`<p style="text-align: center; font-weight: bold;">${characterName.toUpperCase()}</p>`).run();
      // Insert a line break and then start the dialogue
      // Toggle to blockquote for dialogue
      editor.chain().focus().toggleBlockquote().run();
      editor.chain().focus().insertContent('<p></p>').run();
    }
  };

  // Function to add scene heading
  const addSceneHeading = () => {
    const sceneHeading = prompt("Enter scene heading (e.g., INT. LOCATION - TIME):");
    if (sceneHeading) {
      editor.chain().focus().insertContent(`<p class="scene-heading">${sceneHeading.toUpperCase()}</p>`).run();
    }
  };

  // Function to switch to action mode (normal text)
  const switchToAction = () => {
    if (editor.isActive('blockquote')) {
      editor.chain().focus().unsetBlockquote().run();
    }
    // Set to normal paragraph text
    editor.chain().focus().setParagraph().run();
    editor.chain().focus().setNode('paragraph', { class: 'action' }).run();
  };

  // Function to add transition
  const addTransition = () => {
    const transitionText = prompt("Enter transition (e.g., CUT TO:, FADE IN:, etc.):");
    if (transitionText) {
      editor.chain().focus().insertContent(`<p class="transition">${transitionText.toUpperCase()}</p>`).run();
    }
  };

  const handleSubmit = async () => {
    if (!title.trim() || !logline.trim() || !editor.getHTML().trim()) {
      alert("Please fill in all fields.");
      return;
    }

    setIsLoading(true);
    const screenplayData = {
      title,
      logline,
      content: editor.getHTML(),
    };

    try {
      const token = localStorage.getItem("token");
      api.put(`/screenplays/${screenplayId}`,screenplayData, {
        headers: { Authorization: `Bearer ${token}` },
      });
      alert("Screenplay saved successfully!");
      navigate("/");
    } catch (error) {
      console.error("Error saving screenplay:", error);
      alert("Failed to save screenplay. Please try again.");
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreateDraft = async () => {
      const draftName = prompt("Enter a name for your draft: ");
	  
      if (!draftName) {
          alert("Draft name is required");
          return;
      }

      if (!title.trim() || !logline.trim() || !editor.getHTML().trim()) {
          alert("Please fill in all fields.");
          return;
      } 
	  
      const screenplayData = {
          title,
          logline,
          content: editor.getHTML(),
          draftName,
		  draftLogline: logline,
		  draftContent:editor.getHTML(),
		  
      };
	  
	  console.log(screenplayData);

      try {
          const token = localStorage.getItem("token");
          await api.post(`/screenplays/${screenplayId}/drafts`, screenplayData, {
              headers: { Authorization: `Bearer ${token}` },
          });
          alert("Draft Created!");
          navigate("/"); // Redirect to the homepage after draft creation
      } catch (error) {
          console.error("Error saving screenplay:", error);
          alert("Failed to Create Draft. Please try again.");
      } finally {
          setIsLoading(false);
      }
  };


  // Load draft section
  const [updatedDraft, setUpdatedDraft] = useState({
    title: "",
    logline: "",
    content: "",
  });

  const TitleInputRef = useRef(null);
  const LoglineInputRef = useRef(null);
  const ContentInputRef = useRef(null);
  
  useEffect(() => {
    const fetchScreenplayById = async () => {
      if (!screenplayId || draftId) return; // only run if we are not in draft mode

      try {
        const token = localStorage.getItem("token");
        const response = await api.get(`/screenplays/${screenplayId}`, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        });

        const data = response.data;
        setTitle(data.title || "");
        setLogline(data.logline || "");
        if (editor && data.content) {
          editor.commands.setContent(data.content);
        }

      } catch (error) {
        console.error("Failed to fetch screenplay:", error);
      }
    };

    fetchScreenplayById();
  }, [screenplayId, draftId, editor]);


  useEffect(() => {
    const fetchDrafts = async () => {
      if (!screenplayId) return;
      
      setIsLoading(true);
      try {
		
		const token = localStorage.getItem("token");
		
        const response = await api.get(`/screenplays/${screenplayId}/drafts`,{
		          headers: {
		            Authorization: `Bearer ${token}`
		          }
		        });
        setAllDrafts(response.data); // Store drafts in the state
      } catch (error) {
        console.error("Error fetching drafts:", error.response?.data || error.message);
      } finally {
        setIsLoading(false);
      }
    };

    fetchDrafts();
  }, [screenplayId]);

  // Fetching data of a particular Draft so that we can preload it
  useEffect(() => {
    const fetchDraftById = async () => {
      if (!screenplayId || !draftId) return;
      
      setIsLoading(true);
      try {
        const response = await api.get(`/screenplays/${screenplayId}/drafts/${draftId}`);
        setCurrentScreenplay(response.data);
      } catch (error) {
        console.error("Error loading draft:", error.response?.data || error.message);
      } finally {
        setIsLoading(false);
      }
    };

    if (screenplayId && draftId) {
      fetchDraftById();
    }
  }, [screenplayId, draftId]);

  // This fills the input fields
  useEffect(() => {
    if (TitleInputRef.current) {
      TitleInputRef.current.value = currentScreenplay?.title || "";
    }
    if (LoglineInputRef.current) {
      LoglineInputRef.current.value = currentScreenplay?.logline || "";
    }
    if (ContentInputRef.current) {
      ContentInputRef.current.value = currentScreenplay?.content || " ";
    }
  }, [currentScreenplay]);

  const handleChange = () => {
    setUpdatedDraft({
      title: TitleInputRef.current.value,
      logline: LoglineInputRef.current.value,
      content: ContentInputRef.current.value,
    });
  };
  
  

  const handleSubmitAndRedirect = (event) => {
    event.preventDefault();

    try {
      api.post(`/screenplays/${screenplayId}/drafts`, updatedDraft);
    } catch (error) {
      console.error(error.response.data);
    }
  };

  // Handle draft selection with proper animation
  const handleDraftSelection = (e) => {
    const selectedValue = e.target.value;
    setSelectedDraft(selectedValue);

    // Find the selected draft
    const draft = allDrafts.find(d => d.draftId.toString() === selectedValue); // cast to string

	if (draft) {
	  setIsLoading(true);
	  setTimeout(() => {
	    console.log("Loaded draft logline:", draft.draftLogline); // Debug log
	    setTitle(draft.title || "");
	    
	    setLogline(""); // force re-render
	    setTimeout(() => {
	      setLogline(draft.draftLogline || "");
	    }, 10);

	    editor?.commands.setContent(draft.draftContent || "");

	    if (TitleInputRef.current) TitleInputRef.current.value = draft.title || "";
	    if (LoglineInputRef.current) LoglineInputRef.current.value = draft.draftLogline || "";
	    if (ContentInputRef.current) ContentInputRef.current.value = draft.draftContent || "";

	    setCurrentScreenplay(draft);
	    setIsLoading(false);
	  }, 300);
	}
	
	
  };
  
  


  return (
    <div className="editor-container">
      <h1>Create Screenplay</h1>
      <input
	    type="text"
	    placeholder="Enter Title"
	    value={title === "Untitled Screenplay" ? "" : title}
	    onChange={(e) => setTitle(e.target.value || "Untitled Screenplay")}
        className="title-input"
        ref={TitleInputRef}
      />
      <textarea
        placeholder="Enter Logline"
        value={logline}
        onChange={(e) => setLogline(e.target.value)}
        className="logline-input"
        ref={LoglineInputRef}
      />
      <div className="editor-toolbar">
        <button onClick={() => editor.chain().focus().toggleBold().run()}>B</button>
        <button onClick={() => editor.chain().focus().toggleItalic().run()}>I</button>
        <button onClick={() => editor.chain().focus().toggleUnderline().run()}>U</button>
        <button onClick={addSceneHeading}>Scene Heading</button>
        <button onClick={addCharacterDialogue}>Character + Dialogue</button>
        <button onClick={switchToAction}>Action</button>
        <button onClick={addTransition}>Transition</button>
      </div>
	  <EditorContent editor={editor} className="editor-content" />

      
      <div className="dropdown-container">
        <label className="dropdown-label">Load Drafts</label>
        <select 
          className="dropdown" 
          value={selectedDraft} 
          onChange={handleDraftSelection}
        >
          <option value="">-- Select a Draft --</option>
          {allDrafts.map(draft => (
            <option key={draft.draftId} value={draft.draftId}>
              {draft.draftName || `Draft ${draft.draftId}`}
            </option>
          ))}
        </select>
      </div>
      
      <div className="button-container">
        <button 
          onClick={handleSubmit} 
          className={`save-button ${isLoading ? 'loading' : ''}`}
          disabled={isLoading}
        >
          {isLoading ? 'Saving...' : 'Save Screenplay'}
        </button>
        <button 
          onClick={handleCreateDraft} 
          className={`save-button ${isLoading ? 'loading' : ''}`}
          disabled={isLoading}
        >
          {isLoading ? 'Creating...' : 'Create Draft'}
        </button>
      </div>
    </div>
  );
};

export default ScreenplayEditor;