package roomescape.reservation;

import org.springframework.stereotype.Service;
import roomescape.auth.ForbiddenException;
import roomescape.auth.LoginMember;
import roomescape.member.MemberDao;

import java.util.List;

@Service
public class ReservationService {
    private ReservationDao reservationDao;
    private MemberDao memberDao;

    public ReservationService(ReservationDao reservationDao, MemberDao memberDao) {
        this.reservationDao = reservationDao;
        this.memberDao = memberDao;
    }

    public ReservationResponse save(ReservationRequest reservationRequest, LoginMember loginMember) {
        String name = findMemberName(reservationRequest.getName(), loginMember);
        Reservation reservation = reservationDao.save(reservationRequest, name);

        return new ReservationResponse(reservation.getId(), reservation.getName(), reservation.getTheme().getName(), reservation.getDate(), reservation.getTime().getValue());
    }

    private String findMemberName(String name, LoginMember loginMember) {
        if (name == null) {
            return loginMember.name();
        }
        if (!loginMember.isAdmin()) {
            throw new ForbiddenException("관리자만 이름을 지정해 예약할 수 있습니다.");
        }
        return memberDao.findByName(name).getName();
    }

    public void deleteById(Long id) {
        reservationDao.deleteById(id);
    }

    public List<ReservationResponse> findAll() {
        return reservationDao.findAll().stream()
                .map(it -> new ReservationResponse(it.getId(), it.getName(), it.getTheme().getName(), it.getDate(), it.getTime().getValue()))
                .toList();
    }
}
