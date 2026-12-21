import { useState } from 'react'
import { useAuth } from '../contexts/AuthContext'
import { requestPushPermission } from '../lib/onesignal'

type Props = {
  lessonCount: number
  onDone: () => void
}

export default function PushPermissionModal({ lessonCount, onDone }: Props) {
  const { updateProfile } = useAuth()
  const [loading, setLoading] = useState(false)

  const handleYes = async () => {
    setLoading(true)
    try {
      const result = await requestPushPermission()
      await updateProfile({
        // If push couldn't start at all, treat it like "later" so we ask again next time
        push_permission_status: result === 'granted' ? 'granted' : result === 'denied' ? 'dismissed' : 'later',
        push_prompt_lesson_count: lessonCount,
      })
    } catch (err) {
      console.error('Push permission flow failed:', err)
    } finally {
      // Always close — the user must never get stuck on "Einen Moment…"
      setLoading(false)
      onDone()
    }
  }

  const handleLater = async () => {
    setLoading(true)
    try {
      await updateProfile({ push_permission_status: 'later', push_prompt_lesson_count: lessonCount })
    } catch (err) {
      console.error('Saving push choice failed:', err)
    } finally {
      setLoading(false)
      onDone()
    }
  }

  return (
    <div className="modal-overlay">
      <div className="modal-sheet">
        <div className="modal-handle" />
        <div className="growth-modal-emoji">🔥</div>
        <div className="growth-modal-title">Willst du deinen Streak schützen?</div>
        <div className="growth-modal-text">
          Wir erinnern dich einmal täglich, damit dein Streak nicht abreißt.
        </div>
        <div className="modal-actions">
          <button type="button" className="main-btn green" disabled={loading} onClick={handleYes}>
            {loading ? 'Einen Moment…' : 'Ja, erinnere mich'}
          </button>
          <button type="button" className="main-btn gray" disabled={loading} onClick={handleLater}>
            Später
          </button>
        </div>
      </div>
    </div>
  )
}
