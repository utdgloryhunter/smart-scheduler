import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import api from "../lib/api";
import { useAuth } from "../context/AuthContext";

export default function InvitePage() {
  const { inviteCode } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [invite, setInvite] = useState(null);
  const [loading, setLoading] = useState(true);
  const [joining, setJoining] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadInvite() {
      try {
        const { data } = await api.get(`/groups/invites/${inviteCode}`);
        setInvite(data);
      } catch (requestError) {
        setError(requestError.response?.data?.message ?? "Invite not found.");
      } finally {
        setLoading(false);
      }
    }
    loadInvite();
  }, [inviteCode]);

  const joinGroup = async () => {
    try {
      setJoining(true);
      const { data } = await api.post(`/groups/invites/${inviteCode}/accept`);
      navigate(`/app/groups/${data.id}`);
    } finally {
      setJoining(false);
    }
  };

  if (loading) {
    return <div className="grid min-h-screen place-items-center bg-sand">Loading invite...</div>;
  }

  if (error || !invite) {
    return <div className="grid min-h-screen place-items-center bg-sand px-4"><div className="surface-card max-w-lg p-8 text-center text-ink">{error || "Invite not found."}</div></div>;
  }

  return (
    <div className="grid min-h-screen place-items-center px-4 py-8">
      <div className="surface-card w-full max-w-2xl p-8 md:p-10">
        <div className="pill-label">Group invite</div>
        <h1 className="mt-6 font-display text-4xl">Join {invite.groupName}</h1>
        <p className="mt-4 text-sm leading-7 text-ink/65">{invite.groupDescription}</p>
        <div className="mt-6 grid gap-3 md:grid-cols-3">
          <div className="rounded-2xl bg-white/80 px-4 py-4 text-sm text-ink/60">Invited by <span className="font-semibold text-ink">{invite.invitedByName}</span></div>
          <div className="rounded-2xl bg-white/80 px-4 py-4 text-sm text-ink/60">Members <span className="font-semibold text-ink">{invite.memberCount}</span></div>
          <div className="rounded-2xl bg-white/80 px-4 py-4 text-sm text-ink/60">Currency <span className="font-semibold text-ink">{invite.defaultCurrency}</span></div>
        </div>
        <div className="mt-8 flex flex-wrap gap-3">
          {isAuthenticated ? (
            <button className="primary-button" onClick={joinGroup} disabled={joining || invite.alreadyMember}>
              {invite.alreadyMember ? "Already in group" : joining ? "Joining..." : "Join group"}
            </button>
          ) : (
            <>
              <Link className="primary-button" to={`/signup?invite=${invite.inviteCode}`}>Create account to join</Link>
              <Link className="secondary-button" to={`/login?invite=${invite.inviteCode}`}>Log in and join</Link>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
