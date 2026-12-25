import { useState } from "react";
import api from "./api.js";

export default function AskBox({meetingId}) {
    const [question, setQuestion] = useState("");
    const [answer, setAnswer] = useState("");
    const [loading, setLoading] = useState(false);

    async function ask() {
        if (!question.trim()) return;
        setLoading(true);
        setAnswer("");
        try {
            const { data } = await api.post("/rag-service/api/rag/ask", { question,meetingId });
            setAnswer(data.answer);
        } catch {
            setAnswer("Could not get an answer. Try again.");
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="card" style={{ margin: "12px 0", maxWidth: "none" }}>
            <b>Ask your meetings</b>
            <input
                value={question}
                onChange={(e) => setQuestion(e.target.value)}
                placeholder="Who will deploy the website?"
            />
            <button onClick={ask} disabled={loading}>
                {loading ? "Thinking..." : "Ask"}
            </button>
            {answer && <p>{answer}</p>}
        </div>
    );
}