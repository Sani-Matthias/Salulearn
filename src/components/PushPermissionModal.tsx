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
    const granted = await requestPushPermission()
    await updateProfile({
      push_permission_status: granted ? 'granted' : 'dismissed',
      push_prompt_lesson_count: lessonCount,
    })
    setLoading(false)
    onDone()
  }

  const handleLater = async () => {
    await updateProfile({ push_permission_status: 'later', push_prompt_lesson_count: lessonCount })
    onDone()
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
